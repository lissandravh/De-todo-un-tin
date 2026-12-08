'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { ArrowLeft, MessageCircle, MapPin, Store } from 'lucide-react';
import { useStore } from '@/components/StoreProvider';
import { DEFAULT_SETTINGS, type StoreSettings } from '@/lib/types';
import { supabase, supabaseConfigured } from '@/lib/supabase';

type FormData = {
  name: string;
  surname: string;
  phone: string;
  alternatePhone: string;
  address: string;
  houseNumber: string;
  municipality: string;
  province: string;
  delivery: 'delivery' | 'pickup';
  description: string;
};

const initial: FormData = {
  name: '',
  surname: '',
  phone: '',
  alternatePhone: '',
  address: '',
  houseNumber: '',
  municipality: '',
  province: 'La Habana',
  delivery: 'delivery',
  description: '',
};

const INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1100px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const LABEL = 'flex flex-col gap-2 text-[.84rem] font-bold text-[#34445e]';
const INPUT = 'w-full min-w-0 rounded-[9px] border border-[#dce4f0] bg-white px-[13px] py-3 font-normal text-ink outline-none focus:border-[#80a9ff] focus:shadow-[0_0_0_3px_#155eef12]';
const FORM_CARD = 'rounded-2xl border border-line bg-white p-6 max-[600px]:p-[18px]';
const BTN_PRIMARY = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px bg-brand text-white hover:bg-[#0f4bc5]';

export default function OrderPage() {
  const { items, clear } = useStore();
  const [form, setForm] = useState<FormData>(initial);
  const [settings, setSettings] = useState<StoreSettings>(DEFAULT_SETTINGS);
  const [error, setError] = useState('');
  const subtotal = items.reduce((n, x) => n + x.product.price * x.quantity, 0);

  useEffect(() => {
    if (supabaseConfigured && supabase) {
      supabase
        .from('store_settings')
        .select('*')
        .eq('id', 1)
        .maybeSingle()
        .then(({ data }) => {
          if (data) setSettings({ ...DEFAULT_SETTINGS, ...data });
        });
    }
  }, []);

  const fee = form.delivery === 'delivery' ? Number(settings.delivery_fee || 0) : 0;
  const total = subtotal + fee;

  function update<K extends keyof FormData>(key: K, value: FormData[K]) {
    setForm((old) => ({ ...old, [key]: value }));
  }

  function submit(e: React.FormEvent) {
    e.preventDefault();
    setError('');

    if (!items.length) {
      setError('Tu carrito está vacío.');
      return;
    }

    if (items.some((x) => !x.product.available || x.product.stock < x.quantity)) {
      setError(
        'Uno de los productos ya no está disponible en la cantidad solicitada. Regresa al catálogo y revisa el carrito.'
      );
      return;
    }

    const lines = items.map(
      (x) =>
        `• ${x.product.name} — ${x.quantity} x $${x.product.price.toFixed(2)} = $${(
          x.quantity * x.product.price
        ).toFixed(2)} USD`
    );

    const message = [
      '🛍️ *PEDIDO — DE TODO UN TIN*',
      '',
      '*Productos:*',
      ...lines,
      '',
      `*Subtotal:* $${subtotal.toFixed(2)} USD`,
      `*Entrega:* ${form.delivery === 'delivery' ? 'Domicilio' : 'Recogida en tienda'}`,
      ...(form.delivery === 'delivery'
        ? [`*Tarifa de domicilio:* $${fee.toFixed(2)} USD`]
        : []),
      `*TOTAL ESTIMADO:* $${total.toFixed(2)} USD`,
      '',
      '*DATOS DEL CLIENTE*',
      `Nombre: ${form.name}`,
      `Apellidos: ${form.surname}`,
      `Teléfono: ${form.phone}`,
      `Teléfono alternativo: ${form.alternatePhone || 'No indicado'}`,
      ...(form.delivery === 'delivery'
        ? [
            `Dirección: ${form.address}`,
            `Número de casa: ${form.houseNumber}`,
            `Municipio: ${form.municipality}`,
            `Provincia: ${form.province}`,
          ]
        : []),
      ...(form.description.trim()
        ? [`Descripción / indicaciones: ${form.description.trim()}`]
        : []),
      '',
      `Recogida: ${settings.pickup_address}`,
      'Por favor, confirmar disponibilidad y coordinación del pedido.',
    ].join('\n');

    window.location.href = `https://wa.me/${settings.whatsapp.replace(
      /\D/g,
      ''
    )}?text=${encodeURIComponent(message)}`;
  }

  return (
    <section className={INNER}>
      <div className="mb-[35px]">
        <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">CASI LISTO</span>
        <h1 className="my-2.5 font-display text-[clamp(2.2rem,4vw,3.1rem)] font-bold tracking-[-.035em] max-[600px]:text-[2.25rem]">Datos del pedido</h1>
        <p className="m-0 text-base leading-[1.6] text-muted">Completa la información para preparar tu mensaje de WhatsApp.</p>
      </div>

      {items.length === 0 ? (
        <div className="flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted">
          <h2 className="my-[5px] font-display text-[1.5rem] font-bold text-ink">No hay productos en el carrito</h2>
          <Link className={BTN_PRIMARY} href="/#catalogo">
            Volver al catálogo
          </Link>
        </div>
      ) : (
        <form className="grid grid-cols-[minmax(0,1.45fr)_minmax(280px,.8fr)] items-start gap-6 max-[850px]:grid-cols-1" onSubmit={submit}>
          <div className="flex flex-col gap-[18px]">
            <section className={FORM_CARD}>
              <h2 className="mb-5 font-display text-[1.2rem] font-bold">Datos personales</h2>
              <div className="grid grid-cols-2 gap-[17px] max-[600px]:grid-cols-1">
                <label className={LABEL}>
                  Nombre *
                  <input className={INPUT} required maxLength={80} value={form.name} onChange={(e) => update('name', e.target.value)} autoComplete="given-name" />
                </label>
                <label className={LABEL}>
                  Apellidos *
                  <input className={INPUT} required maxLength={100} value={form.surname} onChange={(e) => update('surname', e.target.value)} autoComplete="family-name" />
                </label>
                <label className={LABEL}>
                  Teléfono principal *
                  <input className={INPUT} required type="tel" maxLength={25} value={form.phone} onChange={(e) => update('phone', e.target.value)} placeholder="Ej. +53 5XXXXXXX" autoComplete="tel" />
                </label>
                <label className={LABEL}>
                  Teléfono alternativo
                  <input className={INPUT} type="tel" maxLength={25} value={form.alternatePhone} onChange={(e) => update('alternatePhone', e.target.value)} placeholder="Opcional" />
                </label>
              </div>
            </section>

            <section className={FORM_CARD}>
              <h2 className="mb-5 font-display text-[1.2rem] font-bold">¿Cómo quieres recibirlo?</h2>
              <div className="mb-5 grid grid-cols-2 gap-3 max-[600px]:grid-cols-1">
                <label className={`flex cursor-pointer flex-row items-center gap-[10px] rounded-xl border p-[15px] max-[600px]:p-3 ${form.delivery === 'delivery' ? 'border-brand bg-[#f3f7ff]' : 'border-line'}`}>
                  <input className="accent-brand" type="radio" name="delivery" checked={form.delivery === 'delivery'} onChange={() => update('delivery', 'delivery')} />
                  <MapPin size={21} className="flex-shrink-0 text-brand" />
                  <span className="flex flex-col gap-[5px]">
                    <strong className="text-ink">Domicilio</strong>
                    <small className="text-[.72rem] leading-[1.4] text-muted">Entrega en tu dirección</small>
                  </span>
                </label>
                <label className={`flex cursor-pointer flex-row items-center gap-[10px] rounded-xl border p-[15px] max-[600px]:p-3 ${form.delivery === 'pickup' ? 'border-brand bg-[#f3f7ff]' : 'border-line'}`}>
                  <input className="accent-brand" type="radio" name="delivery" checked={form.delivery === 'pickup'} onChange={() => update('delivery', 'pickup')} />
                  <Store size={21} className="flex-shrink-0 text-brand" />
                  <span className="flex flex-col gap-[5px]">
                    <strong className="text-ink">Recogida en tienda</strong>
                    <small className="text-[.72rem] leading-[1.4] text-muted">{settings.pickup_address}</small>
                  </span>
                </label>
              </div>
              {form.delivery === 'delivery' && (
                <div className="mb-[18px] grid grid-cols-2 gap-[17px] max-[600px]:grid-cols-1">
                  <label className={`${LABEL} col-span-2 max-[600px]:col-auto`}>
                    Dirección exacta *
                    <input className={INPUT} required value={form.address} onChange={(e) => update('address', e.target.value)} autoComplete="street-address" placeholder="Calle, entre calles, reparto…" />
                  </label>
                  <label className={LABEL}>
                    Número de casa *
                    <input className={INPUT} required value={form.houseNumber} onChange={(e) => update('houseNumber', e.target.value)} placeholder="Número o apto." />
                  </label>
                  <label className={LABEL}>
                    Municipio *
                    <input className={INPUT} required value={form.municipality} onChange={(e) => update('municipality', e.target.value)} placeholder="Municipio de La Habana" />
                  </label>
                  <label className={LABEL}>
                    Provincia *
                    <select className={`${INPUT} cursor-pointer`} required value={form.province} onChange={(e) => update('province', e.target.value)}>
                      <option>La Habana</option>
                    </select>
                  </label>
                </div>
              )}
            </section>

            {error && (
              <p className="rounded-[9px] border border-[#f7cdd2] bg-[#fff0f0] p-3 text-[.85rem] text-[#a21e32]" role="alert">
                {error}
              </p>
            )}

            <p className="m-0 text-[.78rem] leading-[1.6] text-muted">
              Al continuar se abrirá WhatsApp con los datos y productos del pedido. Revisa el
              mensaje y pulsa Enviar para completar la solicitud.
            </p>

            <button className={`${BTN_PRIMARY} w-full`} type="submit">
              <MessageCircle size={19} /> Hacer el pedido por WhatsApp
            </button>

            <Link className="flex items-center justify-start gap-1.5 text-[.85rem] font-bold text-brand" href="/carrito">
              <ArrowLeft size={15} /> Volver al carrito
            </Link>
          </div>

          <aside className="sticky top-[100px] rounded-2xl border border-line bg-white p-[23px] shadow-[0_8px_25px_#183a6d06] max-[850px]:static">
            <h2 className="mb-5 font-display text-[1.25rem] font-bold">Tu pedido</h2>
            {items.map((x) => (
              <div className="flex justify-between gap-3 py-2.5 text-[.82rem] text-muted" key={x.product.id}>
                <span>
                  {x.quantity} × {x.product.name}
                </span>
                <strong className="whitespace-nowrap text-ink">${(x.product.price * x.quantity).toFixed(2)}</strong>
              </div>
            ))}
            <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
              <span>Subtotal</span>
              <strong className="whitespace-nowrap text-ink">${subtotal.toFixed(2)} USD</strong>
            </div>
            <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
              <span>{form.delivery === 'delivery' ? 'Domicilio' : 'Recogida'}</span>
              <strong className="whitespace-nowrap text-ink">
                {form.delivery === 'delivery' ? `$${fee.toFixed(2)} USD` : 'Gratis'}
              </strong>
            </div>
            {form.delivery === 'delivery' && settings.delivery_description && (
              <p className="text-[.77rem] leading-[1.6] text-muted">{settings.delivery_description}</p>
            )}
            <div className="mt-2 flex items-center justify-between gap-[15px] border-t border-line py-[18px] font-bold text-ink">
              <span>Total estimado</span>
              <strong className="whitespace-nowrap font-display text-[1.45rem] font-extrabold text-brand-dark">${total.toFixed(2)} USD</strong>
            </div>
            <p className="text-[.77rem] leading-[1.6] text-muted">
              El total se confirma con la tienda antes de completar la compra.
            </p>
          </aside>
        </form>
      )}
    </section>
  );
}
