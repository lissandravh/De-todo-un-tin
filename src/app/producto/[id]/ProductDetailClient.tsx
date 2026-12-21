'use client';

import { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { ArrowLeft, Image as ImageIcon, ShoppingBag } from 'lucide-react';
import { supabase, supabaseConfigured } from '@/lib/supabase';
import { DEMO_PRODUCTS, type Product } from '@/lib/types';
import { useStore } from '@/components/StoreProvider';

const INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1100px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const BACK_LINK = 'inline-flex items-center gap-1.5 text-[.95rem] text-[#2563eb] hover:underline';
const BTN_PRIMARY = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px bg-brand text-white hover:bg-[#0f4bc5]';

export default function DetalleProducto() {
  const params = useParams<{ id: string }>();
  const id = params?.id as string;
  const router = useRouter();
  const { add } = useStore();

  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState('');

  useEffect(() => {
    if (!id) return;

    if (!supabaseConfigured || !supabase) {
      const demo = DEMO_PRODUCTS.find(
        (p) => p.id === id && p.available && p.stock > 0
      );
      setProduct(demo ?? null);
      setLoading(false);
      return;
    }

    let live = true;

    (async () => {
      setLoading(true);

      const { data, error } = await supabase!
        .from('products')
        .select('*, category:categories(id,name)')
        .eq('id', id)
        .maybeSingle();

      if (!live) return;

      if (error) {
        console.error('Error cargando producto:', error);
        setProduct(null);
      } else {
        setProduct(data as Product | null);
      }
      setLoading(false);
    })();

    return () => {
      live = false;
    };
  }, [id]);

  function handleAdd() {
    if (!product) return;
    add(product);
    setNotice(`${product.name} se añadió al carrito.`);
    setTimeout(() => setNotice(''), 2400);
  }

  if (loading) {
    return (
      <section className={INNER}>
        <div className="flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted">Cargando producto…</div>
      </section>
    );
  }

  if (!product) {
    return (
      <section className={INNER}>
        <div className="flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted">
          <h2 className="my-[5px] font-display text-[1.5rem] font-bold text-ink">Producto no encontrado</h2>
          <p className="mb-2.5">Puede que ya no esté disponible o que el enlace sea incorrecto.</p>
          <Link className={BTN_PRIMARY} href="/#catalogo">
            Volver al catálogo
          </Link>
        </div>
      </section>
    );
  }

  return (
    <section className={INNER}>
      <Link className={BACK_LINK} href="/#catalogo">
        <ArrowLeft size={20} /> Volver al catálogo
      </Link>

      <div className="mt-6 grid grid-cols-2 items-start gap-10 max-[860px]:grid-cols-1 max-[860px]:gap-6">
        <div className="flex max-h-[560px] w-full box-border items-center justify-center overflow-hidden rounded-2xl bg-[#f4f4f5] p-3 max-[860px]:mx-auto max-[860px]:aspect-[4/3] max-[860px]:max-h-none max-[860px]:max-w-[420px] max-[480px]:aspect-square max-[480px]:max-w-full">
          {product.image_url ? (
            <img
              src={product.image_url}
              alt={product.name}
              className="block h-auto max-h-full w-full max-w-full rounded-[10px] object-contain object-center"
              loading="lazy"
            />
          ) : (
            <div className="flex min-h-[220px] w-full flex-col items-center justify-center gap-2 text-[#71717a]">
              <ImageIcon size={48} />
              <span>Foto del producto</span>
            </div>
          )}
        </div>

        <div className="flex min-w-0 flex-col gap-[.9rem]">
          {product.category?.name && (
            <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">{product.category.name}</span>
          )}
          <h1 className="m-0 break-words font-display text-[clamp(1.4rem,2.5vw,2rem)] font-bold leading-[1.2] tracking-[-.035em]">
            {product.name}
          </h1>
          <p className="m-0 leading-[1.6] text-[#52525b]">{product.description}</p>

          <div className="mt-2 flex flex-wrap items-baseline justify-between gap-2 max-[480px]:flex-col max-[480px]:items-start">
            <strong className="font-display text-[clamp(1.3rem,2.2vw,1.6rem)] font-extrabold">
              ${Number(product.price).toFixed(2)} <small className="font-sans text-[.9rem]">USD</small>
            </strong>
            <span className="text-[.9rem] text-[#71717a]">Stock: {product.stock}</span>
          </div>

          <button
            className={`${BTN_PRIMARY} w-full`}
            onClick={handleAdd}
            aria-label={`Añadir ${product.name} al carrito`}
          >
            <ShoppingBag size={18} /> Añadir al carrito
          </button>

          <Link className={BACK_LINK} href="/#catalogo">
            Ver más productos
          </Link>
        </div>
      </div>

      {notice && (
        <div className="fixed bottom-6 right-6 z-50 rounded-xl bg-[#0c315f] px-[18px] py-3.5 text-white shadow-card max-[600px]:bottom-3.5 max-[600px]:left-3.5 max-[600px]:right-3.5 max-[600px]:text-center" role="status">
          ✓ {notice}
        </div>
      )}
    </section>
  );
}
