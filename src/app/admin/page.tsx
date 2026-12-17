'use client';

import { useEffect, useState } from 'react';
import { supabase, supabaseConfigured } from '@/lib/supabase';
import type { Category, Product, StoreSettings } from '@/lib/types';
import { DEFAULT_SETTINGS } from '@/lib/types';
import { LogIn, LogOut, Plus, Save, Trash2, Package, Settings, Tags, Search, Pencil, ArrowUp, ArrowDown } from 'lucide-react';

const BLANK_PRODUCT = {
  name: '',
  description: '',
  price: '',
  stock: '0',
  available: true,
  category_id: '',
  image_url: '',
};

const INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1100px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const ADMIN_INNER = 'mx-auto w-[calc(100%_-_48px)] max-w-[1160px] px-5 py-10 max-[600px]:w-[calc(100%_-_30px)] max-[480px]:px-4 max-[480px]:py-6';
const LABEL = 'flex flex-col gap-2 text-[.84rem] font-bold text-[#34445e]';
const INPUT = 'w-full min-w-0 rounded-[9px] border border-[#dce4f0] bg-white px-[13px] py-3 font-normal text-ink outline-none focus:border-[#80a9ff] focus:shadow-[0_0_0_3px_#155eef12]';
const FORM_CARD = 'rounded-2xl border border-line bg-white p-6 max-[600px]:p-[18px]';
const BTN = 'inline-flex items-center justify-center gap-[9px] rounded-[11px] px-[17px] py-[13px] text-[.9rem] font-bold transition-[transform,background] duration-150 hover:-translate-y-px';
const BTN_PRIMARY = `${BTN} bg-brand text-white hover:bg-[#0f4bc5]`;
const BTN_OUTLINE = `${BTN} border border-[#ccd8eb] bg-white text-[#29456f]`;
const ICON_BTN = 'grid h-8 w-8 flex-shrink-0 place-items-center rounded-lg border border-line bg-white text-[#63728a] transition-colors hover:border-[#9bb7ed] hover:text-brand disabled:opacity-[.35]';
const ICON_BTN_DANGER = 'grid h-8 w-8 flex-shrink-0 place-items-center rounded-lg border border-line bg-white text-[#63728a] transition-colors hover:border-[#f0bdc5] hover:text-[#bc3347] disabled:opacity-[.35]';
const EMPTY_STATE = 'flex flex-col items-center gap-2.5 rounded-[18px] border border-dashed border-[#cbd8eb] bg-white px-5 py-[55px] text-center text-muted';
const FORM_ERROR = 'rounded-[9px] border border-[#f7cdd2] bg-[#fff0f0] p-3 text-[.85rem] text-[#a21e32]';
const MUTED_SMALL = 'text-[.77rem] leading-[1.6] text-muted';

async function convertImageToWebp(source: Blob): Promise<Blob> {
  const bitmap = await createImageBitmap(source);
  const scale = Math.min(1, 1600 / Math.max(bitmap.width, bitmap.height));
  const canvas = document.createElement('canvas');
  canvas.width = Math.max(1, Math.round(bitmap.width * scale));
  canvas.height = Math.max(1, Math.round(bitmap.height * scale));
  const context = canvas.getContext('2d');
  if (!context) {
    bitmap.close();
    throw new Error('No se pudo preparar la imagen.');
  }
  context.drawImage(bitmap, 0, 0, canvas.width, canvas.height);
  bitmap.close();
  const webp = await new Promise<Blob>((resolve, reject) => {
    canvas.toBlob(
      (result) => result ? resolve(result) : reject(new Error('El navegador no pudo convertir la imagen a WebP.')),
      'image/webp',
      0.82
    );
  });
  if (webp.type !== 'image/webp') throw new Error('Este navegador no pudo generar imágenes WebP.');
  return webp;
}

export default function AdminPage() {
  const [session, setSession] = useState<any>(null);
  const [isAdmin, setIsAdmin] = useState(false);
  const [authChecked, setAuthChecked] = useState(false);
  const [roleChecked, setRoleChecked] = useState(false);

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  const [products, setProducts] = useState<Product[]>([]);
  const [productSearch, setProductSearch] = useState('');
  const [categories, setCategories] = useState<Category[]>([]);
  const [settings, setSettings] = useState<StoreSettings>(DEFAULT_SETTINGS);

  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const [tab, setTab] = useState<'products' | 'categories' | 'settings'>('products');

  const [newCategory, setNewCategory] = useState('');
  const [editingCategoryId, setEditingCategoryId] = useState<string | null>(null);
  const [editingCategoryName, setEditingCategoryName] = useState('');
  const [draft, setDraft] = useState(BLANK_PRODUCT);
  const [editId, setEditId] = useState<string | null>(null);
  const [imageConversionRunning, setImageConversionRunning] = useState(false);
  const [imageConversionProgress, setImageConversionProgress] = useState('');
  const [imageMigrationRunning, setImageMigrationRunning] = useState(false);
  const [imageMigrationProgress, setImageMigrationProgress] = useState('');

  const normalizeSearchText = (value: string) =>
    value
      .normalize('NFD')
      .replace(/\p{M}/gu, '')
      .toLocaleLowerCase('es')
      .trim();

  const normalizedProductSearch = normalizeSearchText(productSearch);
  const filteredProducts = products.filter((product) => {
    if (!normalizedProductSearch) return true;
    return normalizeSearchText(product.name).includes(normalizedProductSearch);
  });

  useEffect(() => {
    if (!supabase) {
      setAuthChecked(true);
      return;
    }
    supabase.auth.getSession().then(({ data }) => {
      setSession(data.session);
      setAuthChecked(true);
    });
    const {
      data: { subscription },
    } = supabase.auth.onAuthStateChange((_event, s) => {
      setSession(s);
      setRoleChecked(false);
      setAuthChecked(true);
    });
    return () => subscription.unsubscribe();
  }, []);

  useEffect(() => {
    if (!supabase || !session) {
      setRoleChecked(true);
      return;
    }
    let active = true;
    setRoleChecked(false);

    (async () => {
      const { data: profile, error: profileErr } = await supabase!
        .from('profiles')
        .select('role')
        .eq('user_id', session.user.id)
        .maybeSingle();

      if (!active) return;

      if (profileErr) {
        setMessage(`Error leyendo perfil: ${profileErr.message}`);
        setRoleChecked(true);
        return;
      }

      const admin = profile?.role === 'admin';
      setIsAdmin(admin);
      setRoleChecked(true);

      if (!admin) {
        setMessage(
          profile
            ? 'Esta cuenta no tiene permisos de administrador.'
            : "Tu usuario no tiene perfil en la base de datos. Ejecuta el INSERT en public.profiles con role='admin'."
        );
        return;
      }

      const [p, c, s] = await Promise.all([
        supabase!.from('products').select('*').order('created_at', { ascending: false }),
        supabase!.from('categories').select('*').order('position').order('name'),
        supabase!.from('store_settings').select('*').eq('id', 1).maybeSingle(),
      ]);

      if (!active) return;
      if (p.data) setProducts(p.data as Product[]);
      if (c.data) setCategories(c.data as Category[]);
      if (s.data) setSettings({ ...DEFAULT_SETTINGS, ...s.data });
    })();

    return () => {
      active = false;
    };
  }, [session]);

  async function login(e: React.FormEvent) {
    e.preventDefault();
    if (!supabase) {
      setMessage('Configura Supabase en .env.local para habilitar la administración.');
      return;
    }
    setBusy(true);
    const { error } = await supabase.auth.signInWithPassword({ email, password });
    setBusy(false);
    setMessage(error ? 'No se pudo iniciar sesión. Revisa tus credenciales.' : '');
  }

  async function logout() {
    if (!supabase) return;
    await supabase.auth.signOut();
    setIsAdmin(false);
    setProducts([]);
    setCategories([]);
    setMessage('');
  }

  async function refreshProducts() {
    if (!supabase) return;
    const { data } = await supabase
      .from('products')
      .select('*')
      .order('created_at', { ascending: false });
    if (data) setProducts(data as Product[]);
  }

  async function saveProduct(e: React.FormEvent) {
    e.preventDefault();
    if (!supabase || !isAdmin) return;

    setBusy(true);
    const payload = {
      name: draft.name.trim(),
      description: draft.description.trim(),
      price: Number(draft.price),
      stock: Number(draft.stock),
      available: draft.available,
      category_id: draft.category_id || null,
      image_url: draft.image_url || null,
    };

    const result = editId
      ? await supabase.from('products').update(payload).eq('id', editId)
      : await supabase.from('products').insert(payload);

    setBusy(false);

    if (result.error) {
      setMessage(`No se pudo guardar: ${result.error.message}`);
      return;
    }

    setMessage('Producto guardado correctamente.');
    setDraft(BLANK_PRODUCT);
    setEditId(null);
    refreshProducts();
  }

  async function uploadImage(file: File) {
    if (!supabase || !isAdmin) return;
    if (file.size > 5 * 1024 * 1024) {
      setMessage('La imagen original debe pesar menos de 5 MB.');
      return;
    }
    try {
      const webp = await convertImageToWebp(file);
      const { data: authData, error: authError } = await supabase.auth.getSession();
      if (authError || !authData.session?.access_token) {
        throw new Error('Tu sesión expiró. Vuelve a iniciar sesión e inténtalo de nuevo.');
      }
      const formData = new FormData();
      formData.append('file', webp, `${crypto.randomUUID()}.webp`);
      const response = await fetch('/api/cloudinary/upload', {
        method: 'POST',
        headers: { Authorization: `Bearer ${authData.session.access_token}` },
        body: formData,
      });
      const result = await response.json();
      if (!response.ok || !result.secure_url) {
        throw new Error(result.error || 'No se pudo subir la imagen a Cloudinary.');
      }
      setDraft((d) => ({ ...d, image_url: result.secure_url }));
      setMessage('Foto convertida a WebP y subida a Cloudinary. Guarda el producto para aplicar el cambio.');
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'No se pudo convertir la imagen a WebP.');
    }
  }

  async function migrateExistingImagesToCloudinary() {
    if (!supabase || !isAdmin || imageMigrationRunning) return;
    if (!confirm('Se copiarán todas las imágenes del bucket product-images a Cloudinary. Las imágenes originales de Supabase se conservarán. Las URL de los productos se actualizarán solo después de verificar cada subida. ¿Continuar?')) return;

    setImageMigrationRunning(true);
    let uploaded = 0;
    let updatedProducts = 0;
    let failed = 0;

    try {
      const { data: authData, error: authError } = await supabase.auth.getSession();
      const token = authData.session?.access_token;
      if (authError || !token) throw new Error('Tu sesión expiró. Vuelve a iniciar sesión.');

      const allFiles: Array<{ path: string; name: string }> = [];
      async function collectFiles(prefix: string) {
        const { data, error } = await supabase!.storage.from('product-images').list(prefix, {
          limit: 1000,
          sortBy: { column: 'name', order: 'asc' },
        });
        if (error) throw new Error(`No se pudo listar el almacenamiento de Supabase: ${error.message}`);
        for (const item of data || []) {
          const path = prefix ? `${prefix}/${item.name}` : item.name;
          if (item.id === null) {
            await collectFiles(path);
          } else {
            allFiles.push({ path, name: item.name });
          }
        }
      }

      await collectFiles('');
      if (allFiles.length === 0) {
        setMessage('No se encontraron imágenes en el bucket product-images.');
        return;
      }

      for (let index = 0; index < allFiles.length; index += 1) {
        const item = allFiles[index];
        setImageMigrationProgress(`Copiando imagen ${index + 1} de ${allFiles.length}: ${item.name}`);
        try {
          const { data: file, error: downloadError } = await supabase.storage.from('product-images').download(item.path);
          if (downloadError || !file) throw new Error(downloadError?.message || 'No se pudo descargar el archivo original.');

          const formData = new FormData();
          formData.append('file', file, item.name);
          const response = await fetch('/api/cloudinary/upload', {
            method: 'POST',
            headers: { Authorization: `Bearer ${token}` },
            body: formData,
          });
          const result = await response.json();
          if (!response.ok || !result.secure_url) throw new Error(result.error || 'Cloudinary rechazó la imagen.');
          uploaded += 1;

          const { data: publicData } = supabase.storage.from('product-images').getPublicUrl(item.path);
          const { data: rows, error: updateError } = await supabase
            .from('products')
            .update({ image_url: result.secure_url })
            .eq('image_url', publicData.publicUrl)
            .select('id');
          if (updateError) throw new Error(`La imagen se copió, pero no se pudo actualizar el producto: ${updateError.message}`);
          updatedProducts += rows?.length || 0;
        } catch (error) {
          failed += 1;
          console.error('Error migrando imagen a Cloudinary:', item.path, error);
        }
      }

      await refreshProducts();
      setMessage(`Migración finalizada: ${uploaded} de ${allFiles.length} imágenes copiadas a Cloudinary; ${updatedProducts} referencias de productos actualizadas; ${failed} archivos con errores. Los originales de Supabase siguen intactos.`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'No se pudo completar la migración de imágenes.');
    } finally {
      setImageMigrationRunning(false);
      setImageMigrationProgress('');
    }
  }

  async function convertExistingProductImages() {
    if (!supabase || !isAdmin || imageConversionRunning) return;
    const uniqueUrls = Array.from(new Set(
      products
        .map((product) => product.image_url)
        .filter((url): url is string => Boolean(url) && !/\.webp(?:$|[?#])/i.test(url!))
    ));
    if (uniqueUrls.length === 0) {
      setMessage('Todas las fotos del catálogo ya están en formato WebP.');
      return;
    }
    if (!confirm(`Se convertirán ${uniqueUrls.length} fotos del catálogo a WebP. Las imágenes originales se conservarán como respaldo. ¿Continuar?`)) return;

    setImageConversionRunning(true);
    let converted = 0;
    let failed = 0;
    try {
      for (let index = 0; index < uniqueUrls.length; index += 1) {
        const oldUrl = uniqueUrls[index];
        setImageConversionProgress(`Convirtiendo foto ${index + 1} de ${uniqueUrls.length}…`);
        try {
          const downloadResponse = await fetch(oldUrl, { mode: 'cors', cache: 'no-store' });
          if (!downloadResponse.ok) throw new Error(`No se pudo descargar la foto (HTTP ${downloadResponse.status}).`);
          const webp = await convertImageToWebp(await downloadResponse.blob());
          const { data: authData, error: authError } = await supabase.auth.getSession();
          const token = authData.session?.access_token;
          if (authError || !token) throw new Error('Tu sesión expiró. Vuelve a iniciar sesión.');
          const formData = new FormData();
          formData.append('file', webp, `${crypto.randomUUID()}.webp`);
          const response = await fetch('/api/cloudinary/upload', {
            method: 'POST',
            headers: { Authorization: `Bearer ${token}` },
            body: formData,
          });
          const result = await response.json();
          if (!response.ok || !result.secure_url) throw new Error(result.error || 'No se pudo subir la foto a Cloudinary.');
          const { data: updatedRows, error: updateError } = await supabase
            .from('products')
            .update({ image_url: result.secure_url })
            .eq('image_url', oldUrl)
            .select('id');
          if (updateError) throw new Error(updateError.message);
          if (!updatedRows || updatedRows.length === 0) throw new Error('No se encontró ningún producto que use esta foto.');
          setProducts((current) => current.map((product) =>
            product.image_url === oldUrl ? { ...product, image_url: result.secure_url } : product
          ));
          converted += 1;
        } catch (error) {
          failed += 1;
          console.error('Error convirtiendo imagen a WebP:', oldUrl, error);
        }
      }
      await refreshProducts();
      setMessage(`Conversión terminada: ${converted} fotos pasaron a WebP.${failed ? ` ${failed} no se pudieron convertir; sus imágenes originales siguen activas.` : ' Los originales se conservaron como respaldo.'}`);
    } finally {
      setImageConversionRunning(false);
      setImageConversionProgress('');
    }
  }

  async function deleteProduct(id: string) {
    if (!supabase || !isAdmin || !confirm('¿Eliminar este producto?')) return;
    const { error } = await supabase.from('products').delete().eq('id', id);
    setMessage(error ? `Error: ${error.message}` : 'Producto eliminado.');
    refreshProducts();
  }

  async function addCategory(e: React.FormEvent) {
    e.preventDefault();
    if (!supabase || !isAdmin || !newCategory.trim()) return;

    const slug = newCategory
      .trim()
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-|-$/g, '');

    const nextPosition =
    categories.length > 0 ? Math.max(...categories.map((c) => c.position)) + 1 : 1;
      const { error } = await supabase.from('categories').insert({ name: newCategory.trim(), slug, position: nextPosition });

    setMessage(error ? `No se pudo crear: ${error.message}` : 'Categoría creada.');
    setNewCategory('');

    const { data } = await supabase.from('categories').select('*').order('name').order('position')
;
    if (data) setCategories(data as Category[]);
  }

  async function deleteCategory(id: string) {
    if (!supabase || !isAdmin || !confirm('¿Eliminar categoría? Los productos asociados quedarán sin categoría.')) return;
    const { error } = await supabase.from('categories').delete().eq('id', id);
    setMessage(error ? error.message : 'Categoría eliminada.');

    const { data } = await supabase.from('categories').select('*') .order('position')
.order('name');
    if (data) setCategories(data as Category[]);
  }

function startEditCategory(c: Category) {
  setEditingCategoryId(c.id);
  setEditingCategoryName(c.name);
}

function cancelEditCategory() {
  setEditingCategoryId(null);
  setEditingCategoryName('');
}

async function saveCategoryName(id: string) {
  if (!supabase || !isAdmin) return;

  const name = editingCategoryName.trim();
  if (!name) {
    setMessage('El nombre no puede estar vacío.');
    return;
  }

  const slug = name
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');

  const { error } = await supabase
    .from('categories')
    .update({ name, slug })
    .eq('id', id);

  if (error) {
    setMessage(`No se pudo actualizar: ${error.message}`);
    return;
  }

  setMessage('Categoría actualizada.');
  cancelEditCategory();

  const { data } = await supabase
    .from('categories')
    .select('*')
    .order('position')
    .order('name');
  if (data) setCategories(data as Category[]);
}

async function moveCategory(id: string, direction: 'up' | 'down') {
  if (!supabase || !isAdmin) return;

  const sorted = [...categories].sort((a, b) => a.position - b.position);
  const index = sorted.findIndex((c) => c.id === id);
  if (index === -1) return;

  const swapWith = direction === 'up' ? index - 1 : index + 1;
  if (swapWith < 0 || swapWith >= sorted.length) return;

  const a = sorted[index];
  const b = sorted[swapWith];

  const newA = { ...a, position: b.position };
  const newB = { ...b, position: a.position };

  setCategories(
    categories
      .map((c) => (c.id === a.id ? newA : c.id === b.id ? newB : c))
      .sort((x, y) => x.position - y.position)
  );

  const [r1, r2] = await Promise.all([
    supabase.from('categories').update({ position: newA.position }).eq('id', newA.id),
    supabase.from('categories').update({ position: newB.position }).eq('id', newB.id),
  ]);

  if (r1.error || r2.error) {
    setMessage(`No se pudo reordenar: ${r1.error?.message || r2.error?.message}`);
    const { data } = await supabase
      .from('categories')
      .select('*')
      .order('position')
      .order('name');
    if (data) setCategories(data as Category[]);
  } else {
    setMessage('Orden de categorías actualizado.');
  }
}

  async function saveSettings(e: React.FormEvent) {
    e.preventDefault();
    if (!supabase || !isAdmin) return;
    const { error } = await supabase.from('store_settings').upsert({ id: 1, ...settings });
    setMessage(error ? `No se pudo guardar: ${error.message}` : 'Configuración guardada.');
  }

  if (!supabaseConfigured) {
    return (
      <section className={ADMIN_INNER}>
        <div className="mb-[35px]">
          <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">ADMINISTRACIÓN</span>
          <h1 className="my-2.5 font-display text-[clamp(2.2rem,4vw,3.1rem)] font-bold tracking-[-.035em] max-[600px]:text-[2.25rem]">Panel de tu tienda</h1>
          <p className="m-0 text-base leading-[1.6] text-muted">Gestiona productos, categorías y detalles de entrega.</p>
        </div>
        <div className="max-w-[700px] rounded-2xl border border-[#f5df9e] bg-[#fff8e7] p-[25px]">
          <h2 className="font-display text-[1.5rem] font-bold">Falta conectar la base de datos</h2>
          <p className="leading-[1.7] text-[#745516]">
            Para habilitar el panel, crea un proyecto en Supabase, ejecuta{' '}
            <code className="rounded bg-[#fff1c8] px-[5px] py-0.5">supabase/schema.sql</code> y completa las variables de entorno en{' '}
            <code className="rounded bg-[#fff1c8] px-[5px] py-0.5">.env.local</code>. Después reinicia el servidor.
          </p>
        </div>
      </section>
    );
  }

  if (!authChecked) {
    return (
      <section className={ADMIN_INNER}>
        <div className={EMPTY_STATE}>Comprobando sesión…</div>
      </section>
    );
  }

  if (!session) {
    return (
      <section className={ADMIN_INNER}>
        <div className="mb-[35px]">
          <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">ACCESO PRIVADO</span>
          <h1 className="my-2.5 font-display text-[clamp(2.2rem,4vw,3.1rem)] font-bold tracking-[-.035em] max-[600px]:text-[2.25rem]">Administración</h1>
          <p className="m-0 text-base leading-[1.6] text-muted">Esta sección es solo para la persona administradora.</p>
        </div>
        <form className="flex max-w-[430px] flex-col gap-[18px] rounded-[18px] border border-line bg-white p-7 shadow-card" onSubmit={login}>
          <span className="grid h-12 w-12 place-items-center rounded-[14px] bg-sky text-brand">
            <LogIn size={25} />
          </span>
          <h2 className="m-0 font-display text-[1.5rem] font-bold">Iniciar sesión</h2>
          <label className={LABEL}>
            Correo electrónico
            <input className={INPUT} required type="email" value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="username" />
          </label>
          <label className={LABEL}>
            Contraseña
            <input className={INPUT} required type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />
          </label>
          {message && <p className={`${FORM_ERROR} m-0`}>{message}</p>}
          <button className={`${BTN_PRIMARY} w-full`} disabled={busy}>
            {busy ? 'Entrando…' : 'Entrar al panel'}
          </button>
          <p className={`${MUTED_SMALL} mb-0`}>
            Crea primero el usuario en Supabase Authentication y asígnale el rol admin mediante SQL.
          </p>
        </form>
      </section>
    );
  }

  if (!roleChecked) {
    return (
      <section className={ADMIN_INNER}>
        <div className={EMPTY_STATE}>Verificando permisos…</div>
      </section>
    );
  }

  if (!isAdmin) {
    return (
      <section className={INNER}>
        <div className="max-w-[700px] rounded-2xl border border-[#f5df9e] bg-[#fff8e7] p-[25px]">
          <h2 className="font-display text-[1.5rem] font-bold">Acceso denegado</h2>
          <p className="leading-[1.7] text-[#745516]">{message || 'Tu usuario no tiene el rol de administrador.'}</p>
          <button className={BTN_OUTLINE} onClick={logout}>
            Cerrar sesión
          </button>
        </div>
      </section>
    );
  }

  return (
    <section className={ADMIN_INNER}>
      <div className="mb-[25px] flex items-center justify-between gap-5 max-[600px]:items-start">
        <div>
          <span className="text-[.7rem] font-extrabold tracking-[.13em] text-brand">PANEL DE CONTROL</span>
          <h1 className="my-2 font-display text-[2.5rem] font-bold tracking-[-.035em] max-[600px]:text-[2rem]">Hola, administradora</h1>
          <p className="m-0 text-muted">Actualiza el catálogo y la información de tu tienda.</p>
        </div>
        <button className={BTN_OUTLINE} onClick={logout}>
          <LogOut size={16} /> Salir
        </button>
      </div>

      <div className="mb-7 grid grid-cols-3 gap-[15px] max-[600px]:gap-2">
        <div className="grid grid-cols-[30px_1fr] items-center gap-x-2.5 gap-y-[5px] rounded-[14px] border border-line bg-white p-[18px] max-[600px]:grid-cols-1 max-[600px]:gap-[5px] max-[600px]:px-2 max-[600px]:py-3">
          <Package size={21} className="row-span-2 text-brand max-[600px]:row-auto" />
          <span className="text-[.8rem] text-muted max-[600px]:text-[.7rem]">Productos</span>
          <strong className="font-display text-[1.5rem] font-extrabold max-[600px]:text-[1.25rem]">{products.length}</strong>
        </div>
        <div className="grid grid-cols-[30px_1fr] items-center gap-x-2.5 gap-y-[5px] rounded-[14px] border border-line bg-white p-[18px] max-[600px]:grid-cols-1 max-[600px]:gap-[5px] max-[600px]:px-2 max-[600px]:py-3">
          <Tags size={21} className="row-span-2 text-brand max-[600px]:row-auto" />
          <span className="text-[.8rem] text-muted max-[600px]:text-[.7rem]">Categorías</span>
          <strong className="font-display text-[1.5rem] font-extrabold max-[600px]:text-[1.25rem]">{categories.length}</strong>
        </div>
        <div className="grid grid-cols-[30px_1fr] items-center gap-x-2.5 gap-y-[5px] rounded-[14px] border border-line bg-white p-[18px] max-[600px]:grid-cols-1 max-[600px]:gap-[5px] max-[600px]:px-2 max-[600px]:py-3">
          <Settings size={21} className="row-span-2 text-brand max-[600px]:row-auto" />
          <span className="text-[.8rem] text-muted max-[600px]:text-[.7rem]">Disponibles</span>
          <strong className="font-display text-[1.5rem] font-extrabold max-[600px]:text-[1.25rem]">{products.filter((p) => p.available && p.stock > 0).length}</strong>
        </div>
      </div>

      <div className="mb-[22px] flex gap-1.5 overflow-auto border-b border-line">
        <button className={`whitespace-nowrap border-0 border-b-[3px] bg-transparent px-4 py-[13px] font-bold max-[600px]:px-2.5 max-[600px]:py-3 max-[600px]:text-[.8rem] ${tab === 'products' ? 'border-brand text-brand' : 'border-transparent text-muted'}`} onClick={() => setTab('products')}>
          Productos
        </button>
        <button className={`whitespace-nowrap border-0 border-b-[3px] bg-transparent px-4 py-[13px] font-bold max-[600px]:px-2.5 max-[600px]:py-3 max-[600px]:text-[.8rem] ${tab === 'categories' ? 'border-brand text-brand' : 'border-transparent text-muted'}`} onClick={() => setTab('categories')}>
          Categorías
        </button>
        <button className={`whitespace-nowrap border-0 border-b-[3px] bg-transparent px-4 py-[13px] font-bold max-[600px]:px-2.5 max-[600px]:py-3 max-[600px]:text-[.8rem] ${tab === 'settings' ? 'border-brand text-brand' : 'border-transparent text-muted'}`} onClick={() => setTab('settings')}>
          Tienda, pagos y entrega
        </button>
      </div>

      {message && (
        <p className="rounded-[9px] bg-[#eef5ff] px-3.5 py-3 text-[.85rem] text-[#174a9a]" role="status">
          {message}
        </p>
      )}

      {/* -------------------- TAB PRODUCTOS -------------------- */}
      {tab === 'products' && (
        <div className="grid grid-cols-[minmax(290px,.85fr)_minmax(0,1.15fr)] items-start gap-[22px] max-[850px]:grid-cols-1">
          <form className={`${FORM_CARD} flex flex-col gap-4`} onSubmit={saveProduct}>
            <h2 className="mb-0 font-display text-[1.2rem] font-bold">{editId ? 'Editar producto' : 'Añadir producto'}</h2>

            <label className={LABEL}>
              Nombre del producto *
              <input className={INPUT} required value={draft.name} onChange={(e) => setDraft({ ...draft, name: e.target.value })} />
            </label>

            <label className={LABEL}>
              Descripción
              <textarea className={`${INPUT} resize-y`} rows={3} value={draft.description} onChange={(e) => setDraft({ ...draft, description: e.target.value })} />
            </label>

            <div className="grid grid-cols-2 gap-[17px] max-[600px]:grid-cols-1">
              <label className={LABEL}>
                Precio (USD) *
                <input className={INPUT} required type="number" min="0" step="0.01" value={draft.price} onChange={(e) => setDraft({ ...draft, price: e.target.value })} />
              </label>
              <label className={LABEL}>
                Existencias *
                <input className={INPUT} required type="number" min="0" step="1" value={draft.stock} onChange={(e) => setDraft({ ...draft, stock: e.target.value })} />
              </label>
            </div>

            <label className={LABEL}>
              Categoría
              <select className={`${INPUT} cursor-pointer`} value={draft.category_id} onChange={(e) => setDraft({ ...draft, category_id: e.target.value })}>
                <option value="">Sin categoría</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </label>

            <label className={LABEL}>
              Fotografía
              <input
                className={INPUT}
                type="file"
                accept="image/png,image/jpeg,image/webp,image/avif"
                onChange={(e) => {
                  const f = e.target.files?.[0];
                  if (f) uploadImage(f);
                }}
              />
              <small className="font-normal text-muted">JPG, PNG, WebP o AVIF · máximo 5 MB. Se guardará optimizada en WebP.</small>
            </label>

            {draft.image_url && (
              <img className="h-[150px] max-w-full rounded-[10px] bg-[#f3f6fb] object-contain" src={draft.image_url} alt="Vista previa del producto" />
            )}

            <label className="flex flex-row items-center gap-[9px] text-[.84rem] font-bold text-[#34445e]">
              <input className="h-[17px] w-[17px] accent-brand" type="checkbox" checked={draft.available} onChange={(e) => setDraft({ ...draft, available: e.target.checked })} />{' '}
              Mostrar como disponible
            </label>

            <div className="flex flex-wrap gap-2.5">
              <button className={BTN_PRIMARY} disabled={busy}>
                <Save size={16} />
                {busy ? 'Guardando…' : editId ? 'Guardar cambios' : 'Publicar producto'}
              </button>
              {editId && (
                <button
                  type="button"
                  className={BTN_OUTLINE}
                  onClick={() => {
                    setDraft(BLANK_PRODUCT);
                    setEditId(null);
                  }}
                >
                  Cancelar
                </button>
              )}
            </div>
          </form>

          <div className="rounded-2xl border border-line bg-white p-5 max-[850px]:order-2">
            <div className="mb-4">
              <button
                type="button"
                className={BTN_OUTLINE}
                onClick={convertExistingProductImages}
                disabled={imageConversionRunning || products.every((product) => !product.image_url || /\.webp(?:$|[?#])/i.test(product.image_url))}
              >
                {imageConversionRunning ? 'Convirtiendo fotos…' : 'Convertir fotos del catálogo a WebP'}
              </button>
              {imageConversionProgress && <p className={MUTED_SMALL} role="status">{imageConversionProgress}</p>}
              <p className={MUTED_SMALL}>Optimiza las fotos existentes. Los archivos originales se conservan como respaldo.</p>
              <div className="mt-4 border-t border-line pt-4">
                <button
                  type="button"
                  className={BTN_PRIMARY}
                  onClick={migrateExistingImagesToCloudinary}
                  disabled={imageMigrationRunning || imageConversionRunning}
                >
                  {imageMigrationRunning ? 'Migrando imágenes…' : 'Migrar imágenes de Supabase a Cloudinary'}
                </button>
                {imageMigrationProgress && <p className={MUTED_SMALL} role="status">{imageMigrationProgress}</p>}
                <p className={MUTED_SMALL}>Copia todos los archivos del bucket product-images y actualiza las URL de los productos. No elimina los originales de Supabase.</p>
              </div>
            </div>
            <h2 className="font-display text-[1.2rem] font-bold">Catálogo ({filteredProducts.length}{productSearch.trim() ? ` de ${products.length}` : ''})</h2>
            <div className="relative mb-4">
              <Search
                size={18}
                aria-hidden="true"
                className="absolute left-3 top-1/2 -translate-y-1/2 text-[#64748b]"
              />
              <input
                type="search"
                value={productSearch}
                onChange={(e) => setProductSearch(e.target.value)}
                placeholder="Buscar por nombre o descripción..."
                aria-label="Buscar productos por nombre o descripción"
                className="w-full box-border rounded-[10px] border border-[#cbd5e1] py-3 pl-10 pr-3 outline-none focus:border-[#80a9ff]"
              />
            </div>
            {products.length === 0 ? (
              <p className="text-muted">Aún no hay productos. Añade el primero.</p>
            ) : filteredProducts.length === 0 ? (
              <p className="text-muted">No se encontraron productos que coincidan con “{productSearch}”.</p>
            ) : (
              filteredProducts.map((p) => (
                <article className="flex items-center gap-[11px] border-t border-line py-[13px]" key={p.id}>
                  <div className="grid h-[53px] w-[53px] flex-shrink-0 place-items-center overflow-hidden rounded-[10px] bg-[#edf4ff] text-[#8ba2c7]">
                    {p.image_url ? <img className="h-full w-full object-cover" src={p.image_url} alt="" /> : <Package size={20} />}
                  </div>
                  <div className="flex min-w-0 flex-1 flex-col gap-1">
                    <strong className="overflow-hidden text-ellipsis whitespace-nowrap">{p.name}</strong>
                    <span className="text-[.77rem] text-muted">
                      ${Number(p.price).toFixed(2)} USD · Stock: {p.stock}
                    </span>
                    <small className={`text-[.7rem] font-bold ${p.available && p.stock > 0 ? 'text-good' : 'text-[#b34a42]'}`}>
                      {p.available && p.stock > 0 ? 'Disponible' : 'No disponible'}
                    </small>
                  </div>
                  <button
                    className={ICON_BTN}
                    onClick={() => {
                      setDraft({
                        name: p.name,
                        description: p.description || '',
                        price: String(p.price),
                        stock: String(p.stock),
                        available: p.available,
                        category_id: p.category_id || '',
                        image_url: p.image_url || '',
                      });
                      setEditId(p.id);
                    }}
                    aria-label={`Editar ${p.name}`}
                  >
                    <Pencil size={16} />
                  </button>
                  <button
                    className={ICON_BTN_DANGER}
                    onClick={() => deleteProduct(p.id)}
                    aria-label={`Eliminar ${p.name}`}
                  >
                    <Trash2 size={17} />
                  </button>
                </article>
              ))
            )}
          </div>
        </div>
      )}

      {/* -------------------- TAB CATEGORÍAS -------------------- */}
      {tab === 'categories' && (
        <div className={`${FORM_CARD} max-w-[720px]`}>
          <h2 className="mb-5 font-display text-[1.2rem] font-bold">Gestionar categorías</h2>
          <p className="text-[.9rem] leading-[1.6] text-muted">
            Crea las categorías que necesites y usa las flechas para definir el orden en que
            aparecerán en la tienda. Las primeras de la lista serán las primeras que vea el cliente.
          </p>

          <form className="my-[22px] flex gap-2.5 max-[600px]:flex-col" onSubmit={addCategory}>
            <input
              className={INPUT}
              required
              value={newCategory}
              onChange={(e) => setNewCategory(e.target.value)}
              placeholder="Nombre de la categoría"
            />
            <button className={`${BTN_PRIMARY} flex-shrink-0 max-[600px]:w-full`}>
              <Plus size={16} /> Crear
            </button>
          </form>

          {[...categories]
            .sort((a, b) => a.position - b.position)
            .map((c, index, arr) => (
              <div className="flex items-center justify-between border-t border-line py-[13px] font-semibold" key={c.id}>
                {editingCategoryId === c.id ? (
                  <div className="flex w-full items-center gap-2 max-[600px]:flex-wrap">
                    <input
                      autoFocus
                      className="min-w-0 flex-1 rounded-[9px] border border-[#dce4f0] bg-white px-3 py-2.5 text-ink outline-none focus:border-[#80a9ff] focus:shadow-[0_0_0_3px_#155eef12] max-[600px]:basis-full"
                      value={editingCategoryName}
                      onChange={(e) => setEditingCategoryName(e.target.value)}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') saveCategoryName(c.id);
                        if (e.key === 'Escape') cancelEditCategory();
                      }}
                      aria-label={`Nuevo nombre para ${c.name}`}
                    />
                    <button className={`${BTN_PRIMARY} whitespace-nowrap px-3.5 py-2.5 text-[.85rem]`} type="button" onClick={() => saveCategoryName(c.id)}>
                      Guardar
                    </button>
                    <button className={`${BTN_OUTLINE} whitespace-nowrap px-3.5 py-2.5 text-[.85rem]`} type="button" onClick={cancelEditCategory}>
                      Cancelar
                    </button>
                  </div>
                ) : (
                  <>
                    <span>{c.name}</span>

                    <div className="flex items-center gap-1.5">
                      <button className={ICON_BTN} onClick={() => startEditCategory(c)} aria-label={`Editar ${c.name}`} title="Editar nombre">
                        <Pencil size={15} />
                      </button>
                      <button className={ICON_BTN} onClick={() => moveCategory(c.id, 'up')} disabled={index === 0} aria-label={`Subir ${c.name}`} title="Subir">
                        <ArrowUp size={15} />
                      </button>
                      <button className={ICON_BTN} onClick={() => moveCategory(c.id, 'down')} disabled={index === arr.length - 1} aria-label={`Bajar ${c.name}`} title="Bajar">
                        <ArrowDown size={15} />
                      </button>
                      <button className={ICON_BTN_DANGER} onClick={() => deleteCategory(c.id)} aria-label={`Eliminar categoría ${c.name}`}>
                        <Trash2 size={17} />
                      </button>
                    </div>
                  </>
                )}
              </div>
            ))}
        </div>
      )}

      {/* -------------------- TAB CONFIGURACIÓN -------------------- */}
      {tab === 'settings' && (
        <form className={`${FORM_CARD} flex max-w-[720px] flex-col gap-[18px]`} onSubmit={saveSettings}>
          <h2 className="mb-5 font-display text-[1.2rem] font-bold">Información general de la tienda</h2>

          <label className={LABEL}>
            Número de WhatsApp (con código de país, solo números)
            <input className={INPUT} required value={settings.whatsapp} onChange={(e) => setSettings({ ...settings, whatsapp: e.target.value })} />
          </label>

          <label className={LABEL}>
            Dirección fija de recogida
            <textarea className={`${INPUT} resize-y`} required rows={2} value={settings.pickup_address} onChange={(e) => setSettings({ ...settings, pickup_address: e.target.value })} />
          </label>

          <label className={LABEL}>
            Tarifa fija de domicilio (USD)
            <input className={INPUT} required type="number" min="0" step="0.01" value={settings.delivery_fee} onChange={(e) => setSettings({ ...settings, delivery_fee: Number(e.target.value) })} />
          </label>

          <label className={LABEL}>
            Detalles de domicilios
            <textarea className={`${INPUT} resize-y`} rows={4} value={settings.delivery_description} onChange={(e) => setSettings({ ...settings, delivery_description: e.target.value })} />
          </label>

          <label className={LABEL}>
            Métodos de pago
            <textarea className={`${INPUT} resize-y`} rows={5} value={settings.payment_methods} onChange={(e) => setSettings({ ...settings, payment_methods: e.target.value })} placeholder="Describe aquí los métodos de pago aceptados" />
          </label>

          <button className={BTN_PRIMARY}>
            <Save size={16} /> Guardar configuración
          </button>
        </form>
      )}
    </section>
  );
}
