FROM node:20-alpine AS build
WORKDIR /app
# CAs locais (ex.: inspeção HTTPS do Avast). Sem ficheiros .crt, o npm usa só as CAs da imagem.
COPY certs/ /tmp/extra-certs/
RUN set -e; \
    found=0; \
    for f in /tmp/extra-certs/*.crt; do \
      if [ -f "$f" ]; then \
        found=1; \
        cat "$f" >> /etc/ssl/certs/ca-certificates.crt; \
      fi; \
    done; \
    if [ "$found" -eq 1 ]; then \
      cat /tmp/extra-certs/*.crt > /etc/ssl/extra-certs.pem; \
    fi
ENV NODE_EXTRA_CA_CERTS=/etc/ssl/extra-certs.pem
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
