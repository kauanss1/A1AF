package com.a1acarwash.service;

import com.a1acarwash.domain.FormaPagamento;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.Pagamento;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.StatusAgendamento;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.StatusPagamento;
import com.a1acarwash.config.Aes256Service;
import com.a1acarwash.dto.PagamentoRequest;
import com.a1acarwash.dto.PagamentoResponse;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.PagamentoRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;

@Service
public class PagamentoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final OperadoraCartaoGateway operadoraCartaoGateway;
    private final Aes256Service aes256Service;

    public PagamentoService(
            OrdemServicoRepository ordemServicoRepository,
            PagamentoRepository pagamentoRepository,
            OperadoraCartaoGateway operadoraCartaoGateway,
            Aes256Service aes256Service
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.operadoraCartaoGateway = operadoraCartaoGateway;
        this.aes256Service = aes256Service;
    }

    @Transactional
    public PagamentoResponse processar(Long ordemServicoId, PagamentoRequest request) {
        OrdemServico os = ordemServicoRepository.findById(ordemServicoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ordem de servico nao encontrada."
                ));
        if (os.getStatus() != StatusOS.PRONTO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pagamento exige OS com status PRONTO."
            );
        }
        if (os.getPagamento() != null
                && os.getPagamento().getStatus() == StatusPagamento.APROVADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "OS ja possui pagamento confirmado."
            );
        }
        if (os.getStatus() == StatusOS.FINALIZADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "OS finalizada nao pode ser paga novamente."
            );
        }

        Pagamento pagamento = os.getPagamento();
        if (pagamento == null) {
            pagamento = new Pagamento();
        }
        pagamento.setValor(os.getValorTotal());
        pagamento.setFormaPagamento(request.formaPagamento());
        pagamento.setStatus(StatusPagamento.PENDENTE);

        // processar() retorna true para dinheiro/pix (aprovado diretamente no dominio)
        // e false para cartao (precisa de autorizacao da operadora)
        boolean aprovadoPeloDominio = pagamento.processar();

        if (!aprovadoPeloDominio) {
            // cartao: encaminha para gateway externo
            pagamento.setDadosPagamentoCriptografados(
                    aes256Service.encrypt(
                            "operadora=mock;ordem=" + ordemServicoId
                                    + ";forma=" + request.formaPagamento()
                    )
            );
            pagamento.setStatus(StatusPagamento.AUTORIZADO);
            boolean autorizado = request.simularCartaoAprovado() == null
                    ? operadoraCartaoGateway.autorizarPagamento(pagamento.getValor())
                    : request.simularCartaoAprovado();
            if (autorizado) {
                pagamento.setStatus(StatusPagamento.APROVADO);
                pagamento.setDataPagamento(LocalDateTime.now());
            } else {
                pagamento.setStatus(StatusPagamento.RECUSADO);
            }
        }
        // else: dinheiro/pix ja foram aprovados pelo dominio em processar()

        os.setPagamento(pagamento);
        if (pagamento.getStatus() == StatusPagamento.APROVADO) {
            os.atualizarStatus(StatusOS.FINALIZADO);
            if (os.getAgendamento() != null) {
                os.getAgendamento().finalizar();
            }
            if (os.getLavadorAtendente() != null) {
                os.getLavadorAtendente().setStatus(StatusFuncionario.DISPONIVEL);
            }
        }

        os = ordemServicoRepository.save(os);
        Pagamento confirmado = os.getPagamento();
        return map(confirmado, os.getId());
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscar(Long id) {
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pagamento nao encontrado."
                ));
        return map(pagamento, encontrarOrdem(pagamento));
    }

    @Transactional(readOnly = true)
    public byte[] gerarComprovante(Long id) {
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pagamento nao encontrado."
                ));
        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Somente pagamento aprovado gera comprovante."
            );
        }
        Long ordemId = encontrarOrdem(pagamento);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, output);
            document.open();
            Font titulo = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph cabecalho = new Paragraph("A1A Car Wash - Comprovante", titulo);
            cabecalho.setAlignment(Element.ALIGN_CENTER);
            document.add(cabecalho);
            document.add(new Paragraph("Pagamento #" + pagamento.getId()));
            document.add(new Paragraph("Ordem de Servico #" + ordemId));
            document.add(new Paragraph("Valor: R$ " + pagamento.getValor()));
            document.add(new Paragraph("Forma: " + pagamento.getFormaPagamento()));
            document.add(new Paragraph("Status: " + pagamento.getStatus()));
            document.add(new Paragraph("Data: " + pagamento.getDataPagamento()));
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Nao foi possivel gerar o comprovante.",
                    exception
            );
        } finally {
            document.close();
        }
        return output.toByteArray();
    }

    private Long encontrarOrdem(Pagamento pagamento) {
        return ordemServicoRepository.findByPagamentoId(pagamento.getId())
                .map(OrdemServico::getId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ordem de servico do pagamento nao encontrada."
                ));
    }

    private PagamentoResponse map(Pagamento pagamento, Long ordemServicoId) {
        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getValor(),
                pagamento.getFormaPagamento(),
                pagamento.getStatus(),
                pagamento.getDataPagamento(),
                ordemServicoId
        );
    }
}
