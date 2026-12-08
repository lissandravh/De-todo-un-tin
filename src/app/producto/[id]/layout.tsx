import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';
import { createServerSupabase } from '@/lib/supabase-server';

type Props = {
  params: Promise<{ id: string }>;
};

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const { id } = await params;

  let title = 'Producto';
  let description =
    'Descubre este producto en De todo un Tin y coordina tu pedido por WhatsApp.';
  let image: string | null = null;

  try {
    if (process.env.NEXT_PUBLIC_SUPABASE_URL && process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY) {
      const supabase = createServerSupabase();
      const { data } = await supabase
        .from('products')
        .select('name, description, image_url')
        .eq('id', id)
        .maybeSingle();

      if (data) {
        title = data.name || title;
        description = data.description?.slice(0, 160) || description;
        image = data.image_url || null;
      }
    }
  } catch (error) {
    console.error('No se pudieron cargar los metadatos del producto', error);
  }

  return pageMetadata({ title, description, path: `/producto/${id}`, image });
}

export default function ProductoLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
