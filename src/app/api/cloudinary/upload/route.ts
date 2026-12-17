import { createHash, randomUUID } from 'node:crypto';
import { NextResponse } from 'next/server';
import { createClient } from '@supabase/supabase-js';

export const runtime = 'nodejs';

const MAX_FILE_SIZE = 5 * 1024 * 1024;
const ALLOWED_TYPES = new Set(['image/webp']);

export async function POST(request: Request) {
  try {
    const authorization = request.headers.get('authorization') || '';
    const token = authorization.startsWith('Bearer ') ? authorization.slice(7) : '';
    if (!token) {
      return NextResponse.json({ error: 'Debes iniciar sesión para subir imágenes.' }, { status: 401 });
    }

    const supabaseUrl = process.env.NEXT_PUBLIC_SUPABASE_URL;
    const supabaseAnonKey = process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY;
    const cloudName = process.env.CLOUDINARY_CLOUD_NAME;
    const apiKey = process.env.CLOUDINARY_API_KEY;
    const apiSecret = process.env.CLOUDINARY_API_SECRET;

    if (!supabaseUrl || !supabaseAnonKey || !cloudName || !apiKey || !apiSecret) {
      return NextResponse.json({ error: 'Falta configurar Supabase o las credenciales privadas de Cloudinary en el servidor.' }, { status: 500 });
    }

    const supabase = createClient(supabaseUrl, supabaseAnonKey, {
      auth: { persistSession: false, autoRefreshToken: false, detectSessionInUrl: false },
      global: { headers: { Authorization: `Bearer ${token}` } },
    });

    const { data: userData, error: userError } = await supabase.auth.getUser(token);
    if (userError || !userData.user) {
      return NextResponse.json({ error: 'La sesión no es válida. Vuelve a iniciar sesión.' }, { status: 401 });
    }

    const { data: profile, error: profileError } = await supabase
      .from('profiles')
      .select('role')
      .eq('user_id', userData.user.id)
      .maybeSingle();

    if (profileError || profile?.role !== 'admin') {
      return NextResponse.json({ error: 'No tienes permisos de administrador para subir imágenes.' }, { status: 403 });
    }

    const formData = await request.formData();
    const file = formData.get('file');
    if (!(file instanceof File)) {
      return NextResponse.json({ error: 'No se recibió ningún archivo.' }, { status: 400 });
    }
    if (!ALLOWED_TYPES.has(file.type) || file.size > MAX_FILE_SIZE) {
      return NextResponse.json({ error: 'El archivo debe ser WebP y pesar como máximo 5 MB.' }, { status: 400 });
    }

    const timestamp = Math.floor(Date.now() / 1000).toString();
    const folder = 'de-todo-un-tin/products';
    const signatureBase = `folder=${folder}&timestamp=${timestamp}`;
    const signature = createHash('sha1').update(`${signatureBase}${apiSecret}`).digest('hex');
    const uploadForm = new FormData();
    uploadForm.append('file', file, `${randomUUID()}.webp`);
    uploadForm.append('api_key', apiKey);
    uploadForm.append('timestamp', timestamp);
    uploadForm.append('folder', folder);
    uploadForm.append('signature', signature);

    const cloudinaryResponse = await fetch(`https://api.cloudinary.com/v1_1/${cloudName}/image/upload`, {
      method: 'POST',
      body: uploadForm,
      cache: 'no-store',
    });
    const cloudinaryResult = await cloudinaryResponse.json();

    if (!cloudinaryResponse.ok || !cloudinaryResult.secure_url) {
      console.error('Cloudinary upload failed:', cloudinaryResult?.error?.message || cloudinaryResponse.status);
      return NextResponse.json({ error: 'Cloudinary no pudo completar la subida. Revisa la configuración de la cuenta.' }, { status: 502 });
    }

    return NextResponse.json({
      secure_url: cloudinaryResult.secure_url,
      public_id: cloudinaryResult.public_id,
    });
  } catch (error) {
    console.error('Cloudinary upload route error:', error);
    return NextResponse.json({ error: 'Ocurrió un error al subir la imagen.' }, { status: 500 });
  }
}
