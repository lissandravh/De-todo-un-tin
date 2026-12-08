'use client';

import { useState } from 'react';
import Link from 'next/link';
import { ArrowLeft, MessageCircle } from 'lucide-react';

type Transport = 'carro' | 'motocicleta' | 'microbus' | 'triciclo';
type Payment = 'efectivo' | 'transferencia';

type TaxiForm = {
  origin: string;
  destination: string;
  transport: Transport;
  people: string;
  payment: Payment;
  luggage: boolean;
  pet: boolean;
  notes: string;
  phone: string;
  name: string;
};

const initial: TaxiForm = {
  origin: '',
  destination: '',
  transport: 'carro',
  people: '1',
  payment: 'efectivo',
  luggage: false,
  pet: false,
  notes: '',
  phone: '',
  name: '',
};

const TRANSPORTS: { value: Transport; label: string; emoji: string }[] = [
  { value: 'carro', label: 'Carro', emoji: '🚗' },
  { value: 'motocicleta', label: 'Motocicleta', emoji: '🏍️' },
  { value: 'microbus', label: 'Microbús', emoji: '🚐' },
  { value: 'triciclo', label: 'Triciclo', emoji: '🛺' },
];

const PAYMENTS: { value: Payment; label: string; emoji: string }[] = [
  { value: 'efectivo', label: 'Efectivo', emoji: '💵' },
  { value: 'transferencia', label: 'Transferencia', emoji: '💳' },
];

const INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1100px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const LABEL = 'flex flex-col gap-2 text-[.84rem] font-bold text-[#34445e]';
const INPUT = 'w-full min-w-0 rounded-[9px] border border-[#dce4f0] bg-white px-[13px] py-3 font-normal text-ink outline-none focus:border-[#80a9ff] focus:shadow-[0_0_0_3px_#155eef12]';
const FORM_CARD = 'rounded-2xl border border-line bg-white p-6 max-[600px]:p-[18px]';
const BTN_PRIMARY = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px bg-brand text-white hover:bg-[#0f4bc5]';

export default function TaxiPage() {
  const [form, setForm] = useState<TaxiForm>(initial);
  const [error, setError] = useState('');

  function update<K extends keyof TaxiForm>(key: K, value: TaxiForm[K]) {
    setForm((old) => ({ ...old, [key]: value }));
  }

  function submit(e: React.FormEvent) {
    e.preventDefault();
    setError('');

    if (!form.origin.trim() || !form.destination.trim()) {
      setError('Indica el origen y el destino del viaje.');
      return;
    }

    if (!form.name.trim() || !form.phone.trim()) {
      setError('Necesitamos tu nombre y un teléfono de contacto.');
      return;
    }

    const message = [
      '🚕 *SOLICITUD DE TAXI — DE TODO UN TIN*',
      '',
      '*RUTA*',
      `📍 Origen: ${form.origin.trim()}`,
      `📍 Destino: ${form.destination.trim()}`,
      '',
      '*DETALLES DEL VIAJE*',
      `🚕 Transporte: ${TRANSPORTS.find((t) => t.value === form.transport)?.label}`,
      `👩🏻‍🦰 Personas: ${form.people}`,
      `💳 Pago: ${PAYMENTS.find((p) => p.value === form.payment)?.label}`,
      `🧳 Equipaje: ${form.luggage ? 'Sí' : 'No'}`,
      `🐾 Mascota: ${form.pet ? 'Sí' : 'No'}`,
      ...(form.notes.trim() ? [`📝 Notas: ${form.notes.trim()}`] : []),
      '',
      '*CONTACTO*',
      `Nombre: ${form.name.trim()}`,
      `Teléfono: ${form.phone.trim()}`,
      '',
      'Por favor, confirmar disponibilidad y precio del viaje.',
    ].join('\n');

    const whatsapp = '5355133787';
    window.location.href = `https://wa.me/${whatsapp.replace(
      /\D/g,
      ''
    )}?text=${encodeURIComponent(message)}`;
  }

  return (
    <section className={INNER}>
      <div className="mb-[35px]">
        <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">SERVICIO DE TAXI</span>
        <h1 className="my-2.5 font-display text-[clamp(2.2rem,4vw,3.1rem)] font-bold tracking-[-.035em] max-[600px]:text-[2.25rem]">Solicita tu viaje</h1>
        <p className="m-0 text-base leading-[1.6] text-muted">Completa los datos y te enviamos la solicitud por WhatsApp para cotizar tu viaje.</p>
      </div>

      <form className="grid grid-cols-[minmax(0,1.45fr)_minmax(280px,.8fr)] items-start gap-6 max-[850px]:grid-cols-1" onSubmit={submit}>
        <div className="flex flex-col gap-[18px]">
          <section className={FORM_CARD}>
            <h2 className="mb-5 font-display text-[1.2rem] font-bold">Ruta del viaje</h2>

            <label className={LABEL}>
              📍 Origen (calle, entre calles, reparto y municipio) *
              <input className={INPUT} required value={form.origin} onChange={(e) => update('origin', e.target.value)} placeholder="Ej. Calle 23 #456, entre 10 y 12, Vedado, Plaza de la Revolución" />
            </label>

            <label className={`${LABEL} mt-[18px]`}>
              📍 Destino (calle, entre calles, reparto y municipio) *
              <input className={INPUT} required value={form.destination} onChange={(e) => update('destination', e.target.value)} placeholder="Ej. Calle 1ra #100, entre A y B, Miramar, Playa" />
            </label>
          </section>

          <section className={FORM_CARD}>
            <h2 className="mb-5 font-display text-[1.2rem] font-bold">Detalles del viaje</h2>

            <label className={LABEL}>
              🚕 Tipo de transporte *
              <select className={`${INPUT} cursor-pointer`} value={form.transport} onChange={(e) => update('transport', e.target.value as Transport)}>
                {TRANSPORTS.map((t) => (
                  <option key={t.value} value={t.value}>
                    {t.emoji} {t.label}
                  </option>
                ))}
              </select>
            </label>

            <div className="mt-[18px] grid grid-cols-2 gap-[17px] max-[600px]:grid-cols-1">
              <label className={LABEL}>
                👩🏻‍🦰 Cantidad de personas *
                <input className={INPUT} required type="number" min="1" max="20" value={form.people} onChange={(e) => update('people', e.target.value)} />
              </label>

              <label className={LABEL}>
                💳 Método de pago *
                <select className={`${INPUT} cursor-pointer`} value={form.payment} onChange={(e) => update('payment', e.target.value as Payment)}>
                  {PAYMENTS.map((p) => (
                    <option key={p.value} value={p.value}>
                      {p.emoji} {p.label}
                    </option>
                  ))}
                </select>
              </label>
            </div>

            <div className="mt-[18px] flex flex-wrap gap-4">
              <label className="flex flex-row items-center gap-[9px] text-[.84rem] font-bold text-[#34445e]">
                <input className="h-[17px] w-[17px] accent-brand" type="checkbox" checked={form.luggage} onChange={(e) => update('luggage', e.target.checked)} />
                🧳 Viaja con equipaje
              </label>

              <label className="flex flex-row items-center gap-[9px] text-[.84rem] font-bold text-[#34445e]">
                <input className="h-[17px] w-[17px] accent-brand" type="checkbox" checked={form.pet} onChange={(e) => update('pet', e.target.checked)} />
                🐾 Viaja con mascota
              </label>
            </div>

            <label className={`${LABEL} mt-[18px]`}>
              📝 Notas o indicaciones
              <textarea className={`${INPUT} resize-y`} rows={3} maxLength={400} value={form.notes} onChange={(e) => update('notes', e.target.value)} placeholder="Ej. Llevo una maleta grande, salgo a las 8:00 AM…" />
            </label>
          </section>

          <section className={FORM_CARD}>
            <h2 className="mb-5 font-display text-[1.2rem] font-bold">Datos de contacto</h2>
            <div className="grid grid-cols-2 gap-[17px] max-[600px]:grid-cols-1">
              <label className={LABEL}>
                Nombre *
                <input className={INPUT} required value={form.name} onChange={(e) => update('name', e.target.value)} autoComplete="given-name" />
              </label>
              <label className={LABEL}>
                Teléfono *
                <input className={INPUT} required type="tel" value={form.phone} onChange={(e) => update('phone', e.target.value)} placeholder="Ej. +53 5XXXXXXX" autoComplete="tel" />
              </label>
            </div>
          </section>

          {error && (
            <p className="rounded-[9px] border border-[#f7cdd2] bg-[#fff0f0] p-3 text-[.85rem] text-[#a21e32]" role="alert">
              {error}
            </p>
          )}

          <p className="m-0 text-[.78rem] leading-[1.6] text-muted">
            Al continuar se abrirá WhatsApp con los datos del viaje. Revisa el mensaje y pulsa
            Enviar para completar la solicitud.
          </p>

          <button className={`${BTN_PRIMARY} w-full`} type="submit">
            <MessageCircle size={19} /> Solicitar taxi por WhatsApp
          </button>

          <Link className="flex items-center justify-start gap-1.5 text-[.85rem] font-bold text-brand" href="/">
            <ArrowLeft size={15} /> Volver a la tienda
          </Link>
        </div>

        <aside className="rounded-2xl border border-line bg-white p-[23px] shadow-[0_8px_25px_#183a6d06]">
          <h2 className="mb-5 font-display text-[1.25rem] font-bold">Resumen del viaje</h2>

          <div className="flex justify-between gap-3 py-2.5 text-[.82rem] text-muted">
            <span>📍 Origen</span>
            <strong className="whitespace-nowrap text-ink">{form.origin || '—'}</strong>
          </div>
          <div className="flex justify-between gap-3 py-2.5 text-[.82rem] text-muted">
            <span>📍 Destino</span>
            <strong className="whitespace-nowrap text-ink">{form.destination || '—'}</strong>
          </div>

          <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
            <span>🚕 Transporte</span>
            <strong className="whitespace-nowrap text-ink">{TRANSPORTS.find((t) => t.value === form.transport)?.label}</strong>
          </div>
          <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
            <span>👩🏻‍🦰 Personas</span>
            <strong className="whitespace-nowrap text-ink">{form.people}</strong>
          </div>
          <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
            <span>💳 Pago</span>
            <strong className="whitespace-nowrap text-ink">{PAYMENTS.find((p) => p.value === form.payment)?.label}</strong>
          </div>
          <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
            <span>🧳 Equipaje</span>
            <strong className="whitespace-nowrap text-ink">{form.luggage ? 'Sí' : 'No'}</strong>
          </div>
          <div className="flex items-start justify-between gap-[15px] py-3 text-[.86rem] text-muted">
            <span>🐾 Mascota</span>
            <strong className="whitespace-nowrap text-ink">{form.pet ? 'Sí' : 'No'}</strong>
          </div>

          <p className="text-[.77rem] leading-[1.6] text-muted">
            El precio se confirma con la tienda por WhatsApp antes de completar el viaje.
          </p>
        </aside>
      </form>
    </section>
  );
}
