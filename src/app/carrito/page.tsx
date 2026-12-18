'use client';
import Link from 'next/link';
import { Minus, Plus, Trash2, ShoppingBag, ArrowRight } from 'lucide-react';
import { useStore } from '@/components/StoreProvider';

const INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1100px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const BTN_PRIMARY = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px bg-brand text-white hover:bg-[#0f4bc5]';

export default function CartPage() {
  const { items, setQty, remove } = useStore();
  const total = items.reduce((n, x) => n + x.product.price * x.quantity, 0);

  return (
    <section className={INNER}>
      <div className="mb-[35px]">
        <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">TU COMPRA</span>
        <h1 className="my-2.5 font-display text-[clamp(2.2rem,4vw,3.1rem)] font-bold tracking-[-.035em] max-[600px]:text-[2.25rem]">Tu carrito</h1>
        <p className="m-0 text-base leading-[1.6] text-muted">Revisa los productos antes de preparar el pedido.</p>
      </div>

      {items.length === 0 ? (
        <div className="flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted">
          <ShoppingBag size={38} />
          <h2 className="my-[5px] font-display text-[1.5rem] font-bold text-ink">Tu carrito está vacío</h2>
          <p className="mb-2.5">Explora el catálogo y agrega los productos que te interesen.</p>
          <Link className={BTN_PRIMARY} href="/#catalogo">Ir al catálogo <ArrowRight size={17} /></Link>
        </div>
      ) : (
        <div className="grid grid-cols-[minmax(0,1.5fr)_minmax(290px,.8fr)] items-start gap-[25px] max-[850px]:grid-cols-1">
          <div className="rounded-2xl border border-line bg-white px-[22px] max-[600px]:px-[13px]">
            {items.map(({ product, quantity }) => (
              <article className="flex items-center gap-4 border-b border-line py-5 last:border-b-0 max-[600px]:gap-2.5" key={product.id}>
                <div className="grid h-[86px] w-[86px] flex-[0_0_86px] place-items-center overflow-hidden rounded-xl bg-[#edf4ff] text-[#88a1ca] max-[600px]:h-[62px] max-[600px]:w-[62px] max-[600px]:flex-[0_0_62px]">
                  {product.image_url ? (
                    <img className="h-full w-full object-cover" src={product.image_url} alt={product.name} loading="lazy" decoding="async" />
                  ) : (
                    <ShoppingBag size={25} />
                  )}
                </div>
                <div className="min-w-0 flex-1">
                  <h3 className="mb-1.5 mt-0 font-display text-[1.05rem] font-bold max-[600px]:text-[.92rem]">{product.name}</h3>
                  <p className="mb-[11px] mt-0 text-[.8rem] text-muted">${product.price.toFixed(2)} USD por unidad</p>
                  <div className="flex w-max items-center gap-[13px] rounded-lg border border-line px-[7px] py-1">
                    <button className="grid place-items-center border-0 bg-transparent p-[3px] text-brand" onClick={() => (quantity > 1 ? setQty(product.id, quantity - 1) : remove(product.id))} aria-label="Reducir cantidad">
                      <Minus size={14} />
                    </button>
                    <span className="text-[.85rem] font-bold">{quantity}</span>
                    <button className="grid place-items-center border-0 bg-transparent p-[3px] text-brand" onClick={() => setQty(product.id, quantity + 1)} disabled={quantity >= product.stock} aria-label="Aumentar cantidad">
                      <Plus size={14} />
                    </button>
                  </div>
                </div>
                <div className="flex flex-col items-end gap-4 max-[600px]:gap-2.5">
                  <strong className="font-display text-base font-extrabold max-[600px]:text-[.9rem]">${(product.price * quantity).toFixed(2)}</strong>
                  <button className="border-0 bg-transparent p-1 text-[#9ba7b9] hover:text-[#c02f43]" onClick={() => remove(product.id)} aria-label={`Eliminar ${product.name}`}>
                    <Trash2 size={16} />
                  </button>
                </div>
              </article>
            ))}
          </div>

          <aside className="rounded-2xl border border-line bg-white p-[23px] shadow-[0_8px_25px_#183a6d06]">
            <h2 className="mb-5 font-display text-[1.25rem] font-bold">Resumen</h2>
            <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
              <span>Productos ({items.reduce((n, x) => n + x.quantity, 0)})</span>
              <strong className="whitespace-nowrap text-ink">${total.toFixed(2)} USD</strong>
            </div>
            <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
              <span>Domicilio</span>
              <span>Se calcula en el pedido</span>
            </div>
            <div className="mt-2 flex items-center justify-between gap-[15px] border-t border-line py-[18px] font-bold text-ink">
              <span>Subtotal</span>
              <strong className="whitespace-nowrap font-display text-[1.45rem] font-extrabold text-brand-dark">${total.toFixed(2)} USD</strong>
            </div>
            <p className="text-[.77rem] leading-[1.6] text-muted">El coste de entrega, si corresponde, se añadirá según las condiciones de la tienda.</p>
            <Link href="/pedido" className={`${BTN_PRIMARY} mt-2.5 w-full`}>Continuar al pedido <ArrowRight size={17} /></Link>
            <Link href="/#catalogo" className="mt-4 flex items-center justify-center gap-1.5 text-[.85rem] font-bold text-brand">Seguir comprando</Link>
          </aside>
        </div>
      )}
    </section>
  );
}
