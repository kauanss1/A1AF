import type { ButtonHTMLAttributes, MouseEventHandler, ReactNode } from "react";
import { Link } from "react-router-dom";

type ButtonVariant = "primary" | "secondary" | "ghost";

interface ButtonProps extends Omit<ButtonHTMLAttributes<HTMLButtonElement>, "onClick"> {
  children: ReactNode;
  variant?: ButtonVariant;
  to?: string;
  href?: string;
  onClick?: MouseEventHandler<HTMLAnchorElement | HTMLButtonElement>;
}

const variantClasses: Record<ButtonVariant, string> = {
  primary: "bg-brand-600 text-white shadow-glow hover:bg-brand-500",
  secondary: "border border-white/15 bg-white/[0.06] text-white hover:border-brand-400/50 hover:bg-white/10",
  ghost: "text-slate-300 hover:bg-white/[0.06] hover:text-white"
};

export default function Button({
  children,
  variant = "primary",
  className = "",
  to,
  href,
  onClick,
  ...buttonProps
}: ButtonProps) {
  const classes = `inline-flex min-h-11 items-center justify-center gap-2 rounded-xl px-5 py-3 text-sm font-semibold transition duration-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-400 ${variantClasses[variant]} ${className}`;

  if (to) {
    return <Link to={to} className={classes} onClick={onClick}>{children}</Link>;
  }

  if (href) {
    return <a href={href} className={classes} onClick={onClick}>{children}</a>;
  }

  return <button className={classes} onClick={onClick} {...buttonProps}>{children}</button>;
}
