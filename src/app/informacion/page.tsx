'use client';
import { useEffect, useState } from 'react';
import { CreditCard, Truck, Store, MessageCircle } from 'lucide-react';
import { DEFAULT_SETTINGS, type StoreSettings } from '@/lib/types';
import { supabase, supabaseConfigured } from '@/lib/supabase';

const INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1100px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const BTN_PRIMARY = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px bg-brand text-white hover:bg-[#0f4bc5]';

export default function InfoPage() {
  const [settings, setSettings] = useState<StoreSettings>(DEFAULT_SETTINGS);

  useEffect(() => {
    if (supabaseConfigured && supabase)
      supabase
        .from('store_settings')
        .select('*')
        .eq('id', 1)
        .maybeSingle()
        .then(({ data }) => {
          if (data) setSettings({ ...DEFAULT_SETTINGS, ...data });
        });
  }, []);

  return (
    <section className={INNER}>
      <div className="mb-[35px]">
        <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">INFORMACIÓN DE LA TIENDA</span>
        <h1 className="my-2.5 font-display text-[clamp(2.2rem,4vw,3.1rem)] font-bold tracking-[-.035em] max-[600px]:text-[2.25rem]">Pagos y entregas</h1>
        <p className="m-0 text-base leading-[1.6] text-muted">Consulta las opciones disponibles antes de hacer tu pedido.</p>
      </div>

      <div className="grid grid-cols-2 gap-[18px] max-[600px]:grid-cols-1">
        <article className="rounded-2xl border border-line bg-white p-[26px]">
          <span className="mb-[18px] grid h-12 w-12 place-items-center rounded-[14px] bg-sky text-brand"><CreditCard size={24} /></span>
          <h2 className="font-display text-[1.2rem] font-bold">Métodos de pago</h2>
          <p className="text-[.9rem] leading-[1.75] text-muted">{settings.payment_methods}</p>
        </article>

        <article className="rounded-2xl border border-line bg-white p-[26px]">
          <span className="mb-[18px] grid h-12 w-12 place-items-center rounded-[14px] bg-sky text-brand"><Truck size={24} /></span>
          <h2 className="font-display text-[1.2rem] font-bold">Servicio a domicilio</h2>
          <p className="text-[.9rem] leading-[1.75] text-muted">{settings.delivery_description}</p>
          <strong className="my-[15px] block text-brand-dark">Tarifa publicada: ${Number(settings.delivery_fee).toFixed(2)} USD</strong>
          <p className="text-[.9rem] leading-[1.75] text-muted">La disponibilidad y el coste final se confirman con la tienda antes de completar el pedido.</p>
        </article>

        <article className="rounded-2xl border border-line bg-white p-[26px]">
          <span className="mb-[18px] grid h-12 w-12 place-items-center rounded-[14px] bg-sky text-brand"><Store size={24} /></span>
          <h2 className="font-display text-[1.2rem] font-bold">Recogida en tienda</h2>
          <p className="text-[.9rem] leading-[1.75] text-muted">{settings.pickup_address}</p>
          <p className="text-[.9rem] leading-[1.75] text-muted">Coordina el horario de recogida al confirmar el pedido.</p>
        </article>

        <article className="rounded-2xl border border-line bg-white p-[26px]">
          <span className="mb-[18px] grid h-12 w-12 place-items-center rounded-[14px] bg-sky text-brand"><MessageCircle size={24} /></span>
          <h2 className="font-display text-[1.2rem] font-bold">¿Tienes dudas?</h2>
          <p className="text-[.9rem] leading-[1.75] text-muted">Prepara tu pedido desde el catálogo y continúa la coordinación por WhatsApp.</p>
          <a className={BTN_PRIMARY} href={`https://wa.me/${settings.whatsapp.replace(/\D/g, '')}`} target="_blank" rel="noreferrer">Contactar por WhatsApp</a>
        </article>
      </div>
    </section>
  );
}
