'use client';

import { useEffect, useMemo, useState } from 'react';
import { Search, SlidersHorizontal, ShoppingBag, Image as ImageIcon, Car } from 'lucide-react';
import { supabase, supabaseConfigured } from '@/lib/supabase';
import { DEMO_CATEGORIES, DEMO_PRODUCTS, type Category, type Product } from '@/lib/types';
import { useStore } from '@/components/StoreProvider';
import { useRouter } from 'next/navigation';
import { normalizeSearchText } from '@/lib/search';

const BTN = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px';
const BTN_LIGHT = `${BTN} bg-white text-brand-dark`;
const BTN_OUTLINE = `${BTN} border border-[#ccd8eb] bg-white text-[#29456f]`;

export default function HomePage() {
  const [products, setProducts] = useState<Product[]>(
    supabaseConfigured ? [] : DEMO_PRODUCTS.filter((p) => p.available && p.stock > 0)
  );
  const [categories, setCategories] = useState<Category[]>(
    supabaseConfigured ? [] : DEMO_CATEGORIES
  );
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('all');
  const [min, setMin] = useState('');
  const [max, setMax] = useState('');
  const [notice, setNotice] = useState('');
  const { add } = useStore();
  const router = useRouter();

  useEffect(() => {
    if (!supabaseConfigured || !supabase) return;
    let live = true;

    (async () => {
      setLoading(true);
      const [p, c] = await Promise.all([
        supabase
          .from('products')
          .select('*, category:categories(id,name)')
          .eq('available', true)
          .gt('stock', 0)
          .order('created_at', { ascending: false }),
        supabase.from('categories').select('*').order('name'),
      ]);

      if (live) {
        if (!p.error && p.data) setProducts(p.data as Product[]);
        if (!c.error && c.data) setCategories(c.data as Category[]);
        setLoading(false);
      }
    })();

    return () => {
      live = false;
    };
  }, []);

  const shown = useMemo(
    () =>
      products.filter(
        (p) =>
          normalizeSearchText(p.name).includes(normalizeSearchText(search)) &&
          (category === 'all' || p.category_id === category) &&
          (!min || p.price >= Number(min)) &&
          (!max || p.price <= Number(max))
      ),
    [products, search, category, min, max]
  );

  function clearFilters() {
    setSearch('');
    setCategory('all');
    setMin('');
    setMax('');
  }

  function handleAdd(product: Product) {
    add(product);
    setNotice(`${product.name} se añadió al carrito.`);
    setTimeout(() => setNotice(''), 2400);
  }

  return (
    <>
      {/* -------------------- HERO -------------------- */}
      <section className="relative grid min-h-[420px] grid-cols-[1.1fr_.9fr] items-center gap-10 overflow-hidden bg-[linear-gradient(115deg,#0b2b66_0%,#1245a5_60%,#1c63dc_100%)] px-[max(7vw,calc((100vw_-_1160px)/2))] py-[65px] text-white max-[850px]:grid-cols-[1fr_.65fr] max-[850px]:px-8 max-[850px]:py-[55px] max-[600px]:block max-[600px]:min-h-0 max-[600px]:px-6 max-[600px]:pb-[35px] max-[600px]:pt-[47px]">
        <div className="relative z-[2] max-w-[600px]">
          <span className="inline-block text-[.72rem] font-extrabold tracking-[.13em] text-[#d6e5ff]">BIENVENIDO A ¡DE TODO UN TIN!</span>
          <h1 className="mb-4 mt-[17px] font-display text-[clamp(2.7rem,5vw,4.3rem)] font-bold leading-[1.1] tracking-[-.035em] max-[600px]:text-[2.8rem]">
            Tu tienda y tu taxi,
            <br />
            <em className="not-italic text-[#a9caff]">en un solo lugar.</em>
          </h1>
          <p className="mb-7 mt-0 max-w-[500px] text-[1.03rem] leading-[1.8] text-[#d8e5ff] max-[600px]:text-[.93rem]">
            Compra productos para tu hogar, y solicita tu TAXI en La Habana. Arma tu pedido en  [Explorar Catálogo👇], o pide
            tu viaje en [Solicitar Taxi👇], y coordina todo por WhatsApp de forma rápida y sencilla.
          </p>

          <div className="mb-[22px] flex flex-wrap gap-3 max-[600px]:flex-col max-[600px]:items-stretch">
            <a className={`${BTN_LIGHT} max-[600px]:w-full`} href="#catalogo">
              Explorar catálogo <ShoppingBag size={17} />
            </a>
            <a className={`${BTN} border border-white/45 bg-white/[0.12] text-white hover:bg-white/[0.22] max-[600px]:w-full`} href="/taxi">
              <Car size={17} /> Solicitar taxi
            </a>
          </div>
        </div>

        <div className="relative grid h-[300px] place-items-center max-[850px]:scale-[.82] max-[600px]:mb-[-35px] max-[600px]:mt-2.5 max-[600px]:h-[215px] max-[600px]:origin-top max-[600px]:scale-[.78]">
          <div className="absolute h-[300px] w-[300px] rounded-full border border-[#ffffff38]" />
          <div className="absolute h-[230px] w-[230px] rounded-full border border-[#ffffff38] bg-[#ffffff0d]" />
          <div className="relative z-[1] flex h-[230px] w-[245px] rotate-[4deg] flex-col items-center justify-center rounded-[26px] bg-white text-brand-dark shadow-[0_30px_70px_#03194355]">
            <span className="text-[.75rem] font-extrabold tracking-[.2em]">DE TODO</span>
            <strong className="font-display text-[2.8rem] font-extrabold tracking-[-.07em]">un Tin</strong>
            <div className="my-3 flex gap-[13px]">
              <span className="grid h-11 w-11 place-items-center rounded-[13px] bg-[#edf4ff] text-[1.45rem]">🏠</span>
              <span className="grid h-11 w-11 place-items-center rounded-[13px] bg-[#edf4ff] text-[1.45rem]">🛍️</span>
              <span className="grid h-11 w-11 place-items-center rounded-[13px] bg-[#edf4ff] text-[1.45rem]">✨</span>
            </div>
            <small className="text-[.7rem] text-muted">Lo que buscas, más cerca</small>
          </div>
          <span className="absolute right-[12%] top-[22%] text-[2.5rem] text-[#c7dcff]">✦</span>
          <span className="absolute bottom-[17%] left-[10%] text-[2.5rem] text-[#c7dcff]">✧</span>
        </div>
      </section>

      {/* -------------------- CATÁLOGO -------------------- */}
      <section id="catalogo" className="mx-auto w-[calc(100%_-_48px)] max-w-[1160px] pb-20 pt-16 max-[600px]:w-[calc(100%_-_30px)] max-[600px]:pb-[55px] max-[600px]:pt-[42px]">
        <div className="mb-[25px] flex items-end justify-between max-[600px]:items-start max-[600px]:gap-2.5">
          <div>
            <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">NUESTRO CATÁLOGO</span>
            <h2 className="my-2 font-display text-[2rem] font-bold tracking-[-.035em] max-[600px]:text-[1.55rem]">Explora los productos</h2>
            <p className="m-0 leading-[1.6] text-muted max-[600px]:text-[.84rem]">Encuentra lo que necesitas y agrégalo al carrito.</p>
          </div>
          <span className="pb-[5px] text-[.85rem] text-muted max-[600px]:whitespace-nowrap max-[600px]:text-[.75rem]">{shown.length} productos</span>
        </div>

        {/* Filtros */}
        <div className="mb-[22px] grid grid-cols-[minmax(220px,1fr)_minmax(200px,.7fr)_auto] gap-3 max-[850px]:grid-cols-2 max-[600px]:grid-cols-1 max-[600px]:gap-2.5">
          <label className="flex h-12 items-center gap-2.5 rounded-xl border border-line bg-white px-3.5 text-[#78869b]">
            <Search size={19} />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Buscar por nombre..."
              aria-label="Buscar productos por nombre"
              className="w-full min-w-0 border-0 bg-transparent text-ink outline-none"
            />
          </label>

          <label className="flex h-12 items-center gap-2.5 rounded-xl border border-line bg-white px-3.5 text-[#78869b]">
            <SlidersHorizontal size={17} />
            <select value={category} onChange={(e) => setCategory(e.target.value)} className="w-full min-w-0 cursor-pointer border-0 bg-transparent text-ink outline-none">
              <option value="all">Todas las categorías</option>
              {categories
                .filter((c) => !c.id.startsWith('demo-') || !supabaseConfigured)
                .map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
            </select>
          </label>

          <div className="flex items-center gap-2 rounded-xl border border-line bg-white px-2.5 text-[.78rem] text-muted max-[850px]:col-span-2 max-[850px]:h-[46px] max-[600px]:col-auto">
            <span>Precio USD</span>
            <input
              type="number"
              min="0"
              value={min}
              onChange={(e) => setMin(e.target.value)}
              placeholder="Mín."
              aria-label="Precio mínimo"
              className="w-16 min-w-0 rounded-[7px] border border-[#e7ecf4] px-[5px] py-2 outline-brand max-[850px]:flex-1"
            />
            <span>—</span>
            <input
              type="number"
              min="0"
              value={max}
              onChange={(e) => setMax(e.target.value)}
              placeholder="Máx."
              aria-label="Precio máximo"
              className="w-16 min-w-0 rounded-[7px] border border-[#e7ecf4] px-[5px] py-2 outline-brand max-[850px]:flex-1"
            />
          </div>
        </div>

        {/* Aviso demo */}
        {!supabaseConfigured && (
          <div className="my-[18px] rounded-[10px] border border-[#f5df9e] bg-[#fff8e7] px-[15px] py-3 text-[.85rem] text-[#745516]">
            <strong>Vista de demostración.</strong> Conecta Supabase para publicar tu catálogo real.
            Los artículos visibles son ejemplos y debes sustituirlos antes de lanzar la tienda.
          </div>
        )}

        {/* Listado */}
        {loading ? (
          <div className="flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted">Cargando catálogo…</div>
        ) : shown.length === 0 ? (
          <div className="flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted">
            <Search size={30} />
            <h3 className="my-[5px] text-ink">No encontramos productos</h3>
            <p className="mb-2.5">Prueba con otro nombre o cambia los filtros.</p>
            <button className={BTN_OUTLINE} onClick={clearFilters}>
              Limpiar filtros
            </button>
          </div>
        ) : (
          <div className="grid grid-cols-3 gap-[22px] max-[850px]:grid-cols-2 max-[600px]:grid-cols-2 max-[600px]:gap-3">
            {shown.map((p) => (
              <article
                className="cursor-pointer overflow-hidden rounded-[17px] border border-[#e8edf5] bg-white transition-[transform,box-shadow] duration-200 hover:-translate-y-[3px] hover:shadow-card"
                key={p.id}
                onClick={() => router.push(`/producto/${p.id}`)}
              >
                <div className="relative grid aspect-[4/3] place-items-center overflow-hidden bg-[#f8fafc]">
                  {p.image_url ? (
                    <img src={p.image_url} alt={p.name} loading="lazy" decoding="async" className="h-full w-full object-contain" />
                  ) : (
                    <div className="flex flex-col items-center gap-[9px] text-[#8ba2c7]">
                      <ImageIcon size={35} />
                      <span className="text-[.75rem] max-[600px]:text-[.66rem]">Foto del producto</span>
                    </div>
                  )}
                  <span className="absolute left-[13px] top-[13px] rounded-[20px] bg-[#e7f8ee] px-[9px] py-1.5 text-[.69rem] font-bold text-good max-[600px]:left-2 max-[600px]:top-2 max-[600px]:px-[7px] max-[600px]:py-[5px] max-[600px]:text-[.62rem]">Disponible</span>
                </div>

                <div className="p-[18px] max-[600px]:p-3">
                  <span className="text-[.7rem] font-extrabold uppercase tracking-[.06em] text-brand">
                    {p.category?.name ||
                      categories.find((c) => c.id === p.category_id)?.name ||
                      'Productos'}
                  </span>
                  <h3 className="my-2 font-display text-[1.08rem] font-bold max-[600px]:text-[.94rem]">{p.name}</h3>
                  <p className="mb-4 mt-0 h-[38px] overflow-hidden text-[.83rem] leading-[1.5] text-muted max-[600px]:h-[46px] max-[600px]:text-[.76rem]">{p.description}</p>

                  <div className="flex items-center justify-between gap-2 max-[600px]:flex-col max-[600px]:items-start">
                    <strong className="font-display text-[1.25rem] font-extrabold text-brand-dark max-[600px]:text-[1.13rem]">
                      ${Number(p.price).toFixed(2)} <small className="font-sans text-[.67rem] font-semibold text-muted">USD</small>
                    </strong>
                    <button
                      className="flex items-center gap-1.5 rounded-[9px] bg-sky px-[11px] py-2.5 text-[.8rem] font-extrabold text-brand hover:bg-[#dbe8ff] max-[600px]:w-full max-[600px]:justify-center"
                      onClick={(e) => {
                        e.stopPropagation();
                        handleAdd(p);
                      }}
                      aria-label={`Añadir ${p.name} al carrito`}
                    >
                      <ShoppingBag size={17} />
                      <span>Añadir</span>
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      {/* -------------------- TOAST -------------------- */}
      {notice && (
        <div className="fixed bottom-6 right-6 z-50 rounded-xl bg-[#0c315f] px-[18px] py-3.5 text-white shadow-card max-[600px]:bottom-3.5 max-[600px]:left-3.5 max-[600px]:right-3.5 max-[600px]:text-center" role="status">
          ✓ {notice}
        </div>
      )}
    </>
  );
}
