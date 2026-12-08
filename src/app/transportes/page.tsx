'use client';

import Link from 'next/link';
import {
  ArrowLeft,
  Car,
  Bike,
  Bus,
  Caravan,
  Truck,
  Package,
  Home,
  MessageCircle,
  CheckCircle2,
} from 'lucide-react';

const WHATSAPP_NUMBER = '5355133787';

const BTN = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px';
const BTN_PRIMARY = `${BTN} bg-brand text-white hover:bg-[#0f4bc5]`;
const BTN_OUTLINE = `${BTN} border border-[#ccd8eb] bg-white text-[#29456f]`;
const BTN_LIGHT = `${BTN} bg-white text-brand-dark`;

const TAXIS = [
  {
    id: 'carro',
    name: 'Carro',
    icon: Car,
    description:
      'Viajes cómodos para hasta 4 pasajeros con equipaje ligero. Ideal para citas, aeropuerto o recorridos por la ciudad.',
    capacity: '1–4 pasajeros',
    ideal: 'Viajes urbanos y aeropuerto',
    emoji: '🚗',
  },
  {
    id: 'moto',
    name: 'Moto',
    icon: Bike,
    description:
      'La opción más rápida para moverte solo o con un acompañante. Perfecta para trayectos cortos y horas pico.',
    capacity: '1–2 pasajeros',
    ideal: 'Trayectos rápidos y cortos',
    emoji: '🏍️',
  },
  {
    id: 'microbus',
    name: 'Microbús',
    icon: Bus,
    description:
      'Para grupos, familias o equipaje voluminoso. Más espacio y comodidad en un solo viaje.',
    capacity: '6–12 pasajeros',
    ideal: 'Grupos y familias',
    emoji: '🚐',
  },
  {
    id: 'triciclo',
    name: 'Triciclo',
    icon: Caravan,
    description:
      'Alternativa económica y ecológica para distancias cortas. Ideal para barrios y calles estrechas.',
    capacity: '1–3 pasajeros',
    ideal: 'Distancias cortas',
    emoji: '🛺',
  },
];

const CARGA = [
  {
    id: 'carga',
    name: 'Carga pesada',
    icon: Truck,
    description:
      'Transporte de mercancía, equipos o materiales voluminosos. Coordinamos vehículo y personal según el peso y destino.',
    emoji: '🚚',
  },
  {
    id: 'mudanzas',
    name: 'Mudanzas',
    icon: Home,
    description:
      'Traslado de muebles, electrodomésticos y pertenencias. Te acompañamos desde la carga hasta la descarga.',
    emoji: '📦',
  },
];

function waLink(message: string) {
  return `https://wa.me/${WHATSAPP_NUMBER}?text=${encodeURIComponent(message)}`;
}

export default function TransportesPage() {
  return (
    <section className="mx-auto w-[calc(100%_-_48px)] max-w-[1100px] box-border px-5 pb-12 pt-10 max-[640px]:px-4 max-[640px]:pb-10 max-[640px]:pt-6">
      <Link className="inline-flex items-center gap-1.5 text-[.95rem] text-[#2563eb] hover:underline" href="/">
        <ArrowLeft size={20} /> Volver al inicio
      </Link>

      <header className="mb-10 mt-6 flex flex-col gap-[.9rem]">
        <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand"> NUESTROS TRANSPORTES</span>
        <h1 className="m-0 font-display text-[clamp(1.6rem,3.2vw,2.4rem)] font-bold leading-[1.15] tracking-[-.035em]">Muévete y traslada lo que necesites</h1>
        <p className="m-0 max-w-[720px] leading-[1.6] text-[#52525b]">
          Contamos con taxi en carro, moto, microbús y triciclo para tus viajes en La
          Habana. Además, ofrecemos servicio de carga pesada y mudanzas coordinado
          directamente por WhatsApp.
        </p>
        <div className="mt-2 flex flex-wrap gap-3 max-[640px]:flex-col">
          <a className={`${BTN_PRIMARY} max-[640px]:w-full`} href={waLink('Hola, quiero solicitar un taxi. ¿Me pueden ayudar?')} target="_blank" rel="noopener noreferrer">
            <MessageCircle size={18} /> Solicitar taxi por WhatsApp
          </a>
          <Link className={`${BTN_OUTLINE} max-[640px]:w-full`} href="/taxi">
            <Car size={18} /> Formulario de taxi
          </Link>
        </div>
      </header>

      <div className="mb-5 mt-10">
        <h2 className="mb-[.35rem] mt-0 font-display text-[clamp(1.25rem,2.2vw,1.6rem)] font-bold">Tipos de taxi disponibles</h2>
        <p className="m-0 max-w-[720px] leading-[1.55] text-[#52525b]">Elige el vehículo que mejor se adapte a tu viaje.</p>
      </div>

      <div className="grid grid-cols-4 gap-5 max-[1000px]:grid-cols-2 max-[640px]:grid-cols-1">
        {TAXIS.map((t) => {
          const Icon = t.icon;
          return (
            <article className="flex min-w-0 flex-col gap-[.6rem] box-border rounded-2xl border border-[#e4e4e7] bg-white p-5 transition-[transform,box-shadow] duration-150 hover:-translate-y-0.5 hover:shadow-[0_8px_24px_rgba(0,0,0,0.06)]" key={t.id}>
              <div className="flex items-center justify-between">
                <span className="text-[1.6rem] leading-none" aria-hidden="true">{t.emoji}</span>
                <Icon size={22} className="text-[#2563eb]" />
              </div>
              <h3 className="m-0 font-display text-[1.1rem] font-bold">{t.name}</h3>
              <p className="m-0 text-[.92rem] leading-[1.55] text-[#52525b]">{t.description}</p>
              <ul className="my-1 mb-3 flex list-none flex-col gap-[.3rem] p-0">
                <li className="flex items-center gap-[.4rem] text-[.85rem] text-[#3f3f46]"><CheckCircle2 size={15} /> {t.capacity}</li>
                <li className="flex items-center gap-[.4rem] text-[.85rem] text-[#3f3f46]"><CheckCircle2 size={15} /> {t.ideal}</li>
              </ul>
              <a className={`${BTN_PRIMARY} mt-auto w-full`} href={waLink(`Hola, quiero solicitar un taxi en ${t.name}. ¿Me pueden ayudar con la cotización?`)} target="_blank" rel="noopener noreferrer">
                <MessageCircle size={16} /> Pedir {t.name}
              </a>
            </article>
          );
        })}
      </div>

      <div className="mb-5 mt-10">
        <h2 className="mb-[.35rem] mt-0 font-display text-[clamp(1.25rem,2.2vw,1.6rem)] font-bold">Carga pesada y mudanzas</h2>
        <p className="m-0 max-w-[720px] leading-[1.55] text-[#52525b]">
          Estos servicios se coordinan directamente por WhatsApp: cuéntanos qué
          necesitas mover, desde dónde y hasta dónde, y te atendemos con los detalles.
        </p>
      </div>

      <div className="grid grid-cols-2 gap-5 max-[1000px]:grid-cols-2 max-[640px]:grid-cols-1">
        {CARGA.map((c) => {
          const Icon = c.icon;
          return (
            <article className="flex min-w-0 flex-col gap-[.6rem] box-border rounded-2xl border border-[#dbeafe] bg-[#f8fbff] p-5 transition-[transform,box-shadow] duration-150 hover:-translate-y-0.5 hover:shadow-[0_8px_24px_rgba(0,0,0,0.06)]" key={c.id}>
              <div className="flex items-center justify-between">
                <span className="text-[1.6rem] leading-none" aria-hidden="true">{c.emoji}</span>
                <Icon size={22} className="text-[#2563eb]" />
              </div>
              <h3 className="m-0 font-display text-[1.1rem] font-bold">{c.name}</h3>
              <p className="m-0 text-[.92rem] leading-[1.55] text-[#52525b]">{c.description}</p>
              <ul className="my-1 mb-3 flex list-none flex-col gap-[.3rem] p-0">
                <li className="flex items-center gap-[.4rem] text-[.85rem] text-[#3f3f46]"><Package size={15} /> Coordinación por WhatsApp</li>
                <li className="flex items-center gap-[.4rem] text-[.85rem] text-[#3f3f46]"><CheckCircle2 size={15} /> Atención personalizada</li>
              </ul>
              <a className={`${BTN_PRIMARY} mt-auto w-full`} href={waLink(`Hola, necesito el servicio de ${c.name}. ¿Me pueden dar más detalles?`)} target="_blank" rel="noopener noreferrer">
                <MessageCircle size={16} /> Solicitar {c.name}
              </a>
            </article>
          );
        })}
      </div>

      <div className="mt-12 flex flex-col items-center gap-[.6rem] rounded-[18px] bg-[#1d4ed8] px-6 py-8 text-center text-white">
        <h3 className="m-0 font-display text-[clamp(1.15rem,2vw,1.4rem)] font-bold">¿No sabes cuál elegir?</h3>
        <p className="m-0 max-w-[560px] leading-[1.55] text-[#e0e7ff]">
          Escríbenos por WhatsApp y te ayudamos a seleccionar el vehículo o servicio
          adecuado según tu necesidad.
        </p>
        <a className={`${BTN_LIGHT} mt-2`} href={waLink('Hola, necesito ayuda para elegir un servicio de transporte.')} target="_blank" rel="noopener noreferrer">
          <MessageCircle size={18} /> Escríbenos por WhatsApp
        </a>
      </div>
    </section>
  );
}
