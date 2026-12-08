'use client';
import { useState, useEffect, useRef } from 'react';
import Link from 'next/link';
import { ShoppingCart, Store, Menu, X } from 'lucide-react';
import { useStore } from './StoreProvider';

export default function Header() {
  const { count } = useStore();
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!open) return;
    const onClick = (e: MouseEvent) => {
      if (ref.current && !ref.current.contains(e.target as Node)) setOpen(false);
    };
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && setOpen(false);
    document.addEventListener('mousedown', onClick);
    document.addEventListener('keydown', onKey);
    return () => {
      document.removeEventListener('mousedown', onClick);
      document.removeEventListener('keydown', onKey);
    };
  }, [open]);

  return (
    <header className="sticky top-0 z-30 flex h-[78px] items-center border-b border-line bg-white max-[600px]:h-[70px]">
      <div className="mx-auto flex w-[calc(100%_-_48px)] max-w-[1160px] items-center justify-between gap-6 max-[600px]:w-[calc(100%_-_28px)] max-[600px]:gap-2.5">
        <Link href="/" className="flex items-center gap-[11px] font-display text-[1.08rem] font-extrabold leading-[1.15] max-[600px]:gap-2 max-[600px]:text-[.95rem]">
          <span className="grid h-[43px] w-[43px] place-items-center rounded-[13px] bg-brand text-white max-[600px]:h-[38px] max-[600px]:w-[38px]">
            <Store size={22} />
          </span>
          <span>
            De todo un Tin<small className="mt-1 block font-sans text-[.7rem] font-medium tracking-normal text-muted">Tu tienda, a tu manera</small>
          </span>
        </Link>

        {/* Nav escritorio */}
        <nav className="hidden items-center gap-[30px] text-[.9rem] font-semibold md:flex max-[600px]:gap-2.5">
          <Link className="text-[#43516a] hover:text-brand max-[600px]:hidden" href="/#catalogo">Catálogo</Link>
          <Link className="text-[#43516a] hover:text-brand max-[600px]:hidden" href="/transportes">Transportes</Link>
          <Link className="text-[#43516a] hover:text-brand max-[600px]:hidden" href="/informacion">Pagos y entregas</Link>
          <Link className="flex items-center gap-2 rounded-xl bg-sky px-[13px] py-2.5 text-brand max-[600px]:px-2.5 max-[600px]:py-[9px] max-[600px]:text-[.8rem]" href="/carrito">
            <ShoppingCart size={19} /> Carrito <b className="grid h-[22px] min-w-[22px] place-items-center rounded-[20px] bg-brand text-[.72rem] text-white">{count}</b>
          </Link>
        </nav>

        {/* Menú móvil */}
        <div ref={ref} className="relative ml-auto md:hidden">
          <button
            type="button"
            aria-label={open ? 'Cerrar menú' : 'Abrir menú'}
            aria-expanded={open}
            onClick={() => setOpen((v) => !v)}
            className={`inline-flex h-10 w-10 items-center justify-center rounded-[10px] border border-[#e5e7eb] bg-white text-[#111827] transition-[background,box-shadow] ${open ? 'shadow-[0_2px_8px_rgba(0,0,0,.08)]' : ''}`}
          >
            {open ? <X size={20} /> : <Menu size={20} />}
          </button>

          {open && (
            <>
              <div onClick={() => setOpen(false)} className="fixed inset-0 z-40 bg-black/25" />
              <div
                role="menu"
                className="absolute right-0 top-[calc(100%_+_8px)] z-50 min-w-[230px] rounded-[14px] border border-[#eceef1] bg-white p-2 shadow-[0_12px_32px_rgba(0,0,0,0.12),0_2px_8px_rgba(0,0,0,0.06)]"
              >
                <MenuLink href="/#catalogo" onClick={() => setOpen(false)}>Catálogo</MenuLink>
                <MenuLink href="/transportes" onClick={() => setOpen(false)}>Transportes</MenuLink>
                <MenuLink href="/informacion" onClick={() => setOpen(false)}>Pagos y entregas</MenuLink>

                <div className="mx-1 my-1.5 h-px bg-[#f1f3f5]" />

                <MenuLink
                  href="/carrito"
                  onClick={() => setOpen(false)}
                  icon={<ShoppingCart size={17} />}
                  badge={count}
                >
                  Carrito
                </MenuLink>
              </div>
            </>
          )}
        </div>
      </div>
    </header>
  );
}

function MenuLink({
  href,
  onClick,
  children,
  icon,
  badge,
}: {
  href: string;
  onClick: () => void;
  children: React.ReactNode;
  icon?: React.ReactNode;
  badge?: number;
}) {
  return (
    <Link
      href={href}
      onClick={onClick}
      className="flex items-center gap-2.5 rounded-lg px-3 py-2.5 text-[15px] font-medium text-[#111827] hover:bg-[#f5f7fa]"
    >
      {icon}
      <span className="flex-1">{children}</span>
      {badge !== undefined && badge > 0 && (
        <span className="min-w-5 rounded-full bg-[#111827] px-[7px] py-px text-center text-xs font-bold text-white">
          {badge}
        </span>
      )}
    </Link>
  );
}
