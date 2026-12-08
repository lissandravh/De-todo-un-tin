'use client';

import { useEffect, useState } from 'react';
import { supabase, supabaseConfigured } from '@/lib/supabase';
import type { Category, Product, StoreSettings } from '@/lib/types';
import { DEFAULT_SETTINGS } from '@/lib/types';
import { LogIn, LogOut, Plus, Save, Trash2, Package, Settings, Tags, Search } from 'lucide-react';

const BLANK_PRODUCT = {
  name: '',
  description: '',
  price: '',
  stock: '0',
  available: true,
  category_id: '',
  image_url: '',
};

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

  // ------------------------------------------------------------
  // Sesión
  // ------------------------------------------------------------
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

  // ------------------------------------------------------------
  // Rol + datos
  // ------------------------------------------------------------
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

  // ------------------------------------------------------------
  // Acciones: auth
  // ------------------------------------------------------------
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

  // ------------------------------------------------------------
  // Acciones: productos
  // ------------------------------------------------------------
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
      const path = `${crypto.randomUUID()}.webp`;
      const { error } = await supabase.storage.from('product-images').upload(path, webp, {
        upsert: false, contentType: 'image/webp', cacheControl: '31536000',
      });
      if (error) {
        setMessage(`No se pudo subir la imagen: ${error.message}`);
        return;
      }
      const { data } = supabase.storage.from('product-images').getPublicUrl(path);
      setDraft((d) => ({ ...d, image_url: data.publicUrl }));
      setMessage('Foto convertida y subida en WebP. Guarda el producto para aplicar el cambio.');
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'No se pudo convertir la imagen a WebP.');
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
        let uploadedPath: string | null = null;
        try {
          const response = await fetch(oldUrl, { mode: 'cors', cache: 'no-store' });
          if (!response.ok) throw new Error(`No se pudo descargar la foto (HTTP ${response.status}).`);
          const webp = await convertImageToWebp(await response.blob());
          uploadedPath = `${crypto.randomUUID()}.webp`;
          const { error: uploadError } = await supabase.storage.from('product-images').upload(uploadedPath, webp, {
            upsert: false, contentType: 'image/webp', cacheControl: '31536000',
          });
          if (uploadError) throw new Error(uploadError.message);
          const { data: publicData } = supabase.storage.from('product-images').getPublicUrl(uploadedPath);
          const { data: updatedRows, error: updateError } = await supabase
            .from('products')
            .update({ image_url: publicData.publicUrl })
            .eq('image_url', oldUrl)
            .select('id');
          if (updateError) throw new Error(updateError.message);
          if (!updatedRows || updatedRows.length === 0) throw new Error('No se encontró ningún producto que use esta foto.');
          setProducts((current) => current.map((product) =>
            product.image_url === oldUrl ? { ...product, image_url: publicData.publicUrl } : product
          ));
          converted += 1;
        } catch (error) {
          if (uploadedPath) await supabase.storage.from('product-images').remove([uploadedPath]);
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

  // ------------------------------------------------------------
  // Acciones: categorías
  // ------------------------------------------------------------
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

  // ------------------------------------------------------------
// Acciones: editar nombre de categoría
// ------------------------------------------------------------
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
  // ------------------------------------------------------------
// Acciones: reordenar categorías
// ------------------------------------------------------------
async function moveCategory(id: string, direction: 'up' | 'down') {
  if (!supabase || !isAdmin) return;

  const sorted = [...categories].sort((a, b) => a.position - b.position);
  const index = sorted.findIndex((c) => c.id === id);
  if (index === -1) return;

  const swapWith = direction === 'up' ? index - 1 : index + 1;
  if (swapWith < 0 || swapWith >= sorted.length) return;

  const a = sorted[index];
  const b = sorted[swapWith];

  // Intercambio de posiciones
  const newA = { ...a, position: b.position };
  const newB = { ...b, position: a.position };

  // Actualización optimista (se ve al instante)
  setCategories(
    categories
      .map((c) => (c.id === a.id ? newA : c.id === b.id ? newB : c))
      .sort((x, y) => x.position - y.position)
  );

  // Persistir en Supabase
  const [r1, r2] = await Promise.all([
    supabase.from('categories').update({ position: newA.position }).eq('id', newA.id),
    supabase.from('categories').update({ position: newB.position }).eq('id', newB.id),
  ]);

  if (r1.error || r2.error) {
    setMessage(`No se pudo reordenar: ${r1.error?.message || r2.error?.message}`);
    // Revertir recargando desde BD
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

  // ------------------------------------------------------------
  // Acciones: configuración
  // ------------------------------------------------------------
  async function saveSettings(e: React.FormEvent) {
    e.preventDefault();
    if (!supabase || !isAdmin) return;
    const { error } = await supabase.from('store_settings').upsert({ id: 1, ...settings });
    setMessage(error ? `No se pudo guardar: ${error.message}` : 'Configuración guardada.');
  }

  // ------------------------------------------------------------
  // Render: Supabase no configurado
  // ------------------------------------------------------------
  if (!supabaseConfigured) {
    return (
      <section className="inner-page admin-page">
        <div className="page-title">
          <span className="eyebrow blue">ADMINISTRACIÓN</span>
          <h1>Panel de tu tienda</h1>
          <p>Gestiona productos, categorías y detalles de entrega.</p>
        </div>
        <div className="admin-warning">
          <h2>Falta conectar la base de datos</h2>
          <p>
            Para habilitar el panel, crea un proyecto en Supabase, ejecuta{' '}
            <code>supabase/schema.sql</code> y completa las variables de entorno en{' '}
            <code>.env.local</code>. Después reinicia el servidor.
          </p>
        </div>
      </section>
    );
  }

  // Render: comprobando sesión
  if (!authChecked) {
    return (
      <section className="inner-page admin-page">
        <div className="empty-state">Comprobando sesión…</div>
      </section>
    );
  }

  // Render: sin sesión → login
  if (!session) {
    return (
      <section className="inner-page admin-page">
        <div className="page-title">
          <span className="eyebrow blue">ACCESO PRIVADO</span>
          <h1>Administración</h1>
          <p>Esta sección es solo para la persona administradora.</p>
        </div>
        <form className="login-card" onSubmit={login}>
          <span className="admin-logo">
            <LogIn size={25} />
          </span>
          <h2>Iniciar sesión</h2>
          <label>
            Correo electrónico
            <input
              required
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="username"
            />
          </label>
          <label>
            Contraseña
            <input
              required
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
            />
          </label>
          {message && <p className="form-error">{message}</p>}
          <button className="button button-primary full-button" disabled={busy}>
            {busy ? 'Entrando…' : 'Entrar al panel'}
          </button>
          <p className="muted small">
            Crea primero el usuario en Supabase Authentication y asígnale el rol admin mediante SQL.
          </p>
        </form>
      </section>
    );
  }

  // Render: verificando rol
  if (!roleChecked) {
    return (
      <section className="inner-page admin-page">
        <div className="empty-state">Verificando permisos…</div>
      </section>
    );
  }

  // Render: no admin
  if (!isAdmin) {
    return (
      <section className="inner-page">
        <div className="admin-warning">
          <h2>Acceso denegado</h2>
          <p>{message || 'Tu usuario no tiene el rol de administrador.'}</p>
          <button className="button button-outline" onClick={logout}>
            Cerrar sesión
          </button>
        </div>
      </section>
    );
  }

  // ------------------------------------------------------------
  // Render: panel de admin
  // ------------------------------------------------------------
  return (
    <section className="inner-page admin-page">
      <div className="admin-heading">
        <div>
          <span className="eyebrow blue">PANEL DE CONTROL</span>
          <h1>Hola, administradora</h1>
          <p>Actualiza el catálogo y la información de tu tienda.</p>
        </div>
        <button className="button button-outline" onClick={logout}>
          <LogOut size={16} /> Salir
        </button>
      </div>

      <div className="admin-stats">
        <div>
          <Package size={21} />
          <span>Productos</span>
          <strong>{products.length}</strong>
        </div>
        <div>
          <Tags size={21} />
          <span>Categorías</span>
          <strong>{categories.length}</strong>
        </div>
        <div>
          <Settings size={21} />
          <span>Disponibles</span>
          <strong>{products.filter((p) => p.available && p.stock > 0).length}</strong>
        </div>
      </div>

      <div className="admin-tabs">
        <button className={tab === 'products' ? 'active' : ''} onClick={() => setTab('products')}>
          Productos
        </button>
        <button className={tab === 'categories' ? 'active' : ''} onClick={() => setTab('categories')}>
          Categorías
        </button>
        <button className={tab === 'settings' ? 'active' : ''} onClick={() => setTab('settings')}>
          Tienda, pagos y entrega
        </button>
      </div>

      {message && (
        <p className="admin-message" role="status">
          {message}
        </p>
      )}

      {/* -------------------- TAB PRODUCTOS -------------------- */}
      {tab === 'products' && (
        <div className="admin-columns">
          <form className="form-card admin-editor" onSubmit={saveProduct}>
            <h2>{editId ? 'Editar producto' : 'Añadir producto'}</h2>

            <label>
              Nombre del producto *
              <input
                required
                value={draft.name}
                onChange={(e) => setDraft({ ...draft, name: e.target.value })}
              />
            </label>

            <label>
              Descripción
              <textarea
                rows={3}
                value={draft.description}
                onChange={(e) => setDraft({ ...draft, description: e.target.value })}
              />
            </label>

            <div className="form-grid">
              <label>
                Precio (USD) *
                <input
                  required
                  type="number"
                  min="0"
                  step="0.01"
                  value={draft.price}
                  onChange={(e) => setDraft({ ...draft, price: e.target.value })}
                />
              </label>
              <label>
                Existencias *
                <input
                  required
                  type="number"
                  min="0"
                  step="1"
                  value={draft.stock}
                  onChange={(e) => setDraft({ ...draft, stock: e.target.value })}
                />
              </label>
            </div>

            <label>
              Categoría
              <select
                value={draft.category_id}
                onChange={(e) => setDraft({ ...draft, category_id: e.target.value })}
              >
                <option value="">Sin categoría</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Fotografía
              <input
                type="file"
                accept="image/png,image/jpeg,image/webp,image/avif"
                onChange={(e) => {
                  const f = e.target.files?.[0];
                  if (f) uploadImage(f);
                }}
              />
              <small>JPG, PNG, WebP o AVIF · máximo 5 MB. Se guardará optimizada en WebP.</small>
            </label>

            {draft.image_url && (
              <img className="admin-image-preview" src={draft.image_url} alt="Vista previa del producto" />
            )}

            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={draft.available}
                onChange={(e) => setDraft({ ...draft, available: e.target.checked })}
              />{' '}
              Mostrar como disponible
            </label>

            <div className="editor-actions">
              <button className="button button-primary" disabled={busy}>
                <Save size={16} />
                {busy ? 'Guardando…' : editId ? 'Guardar cambios' : 'Publicar producto'}
              </button>
              {editId && (
                <button
                  type="button"
                  className="button button-outline"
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

          <div className="admin-product-list">
            <div style={{ marginBottom: '1rem' }}>
              <button
                type="button"
                className="button button-outline"
                onClick={convertExistingProductImages}
                disabled={imageConversionRunning || products.every((product) => !product.image_url || /\.webp(?:$|[?#])/i.test(product.image_url))}
              >
                {imageConversionRunning ? 'Convirtiendo fotos…' : 'Convertir fotos del catálogo a WebP'}
              </button>
              {imageConversionProgress && <p className="muted small" role="status">{imageConversionProgress}</p>}
              <p className="muted small">Optimiza las fotos existentes. Los archivos originales se conservan como respaldo.</p>
            </div>
            <h2>Catálogo ({filteredProducts.length}{productSearch.trim() ? ` de ${products.length}` : ''})</h2>
            <div style={{ position: 'relative', marginBottom: '1rem' }}>
              <Search
                size={18}
                aria-hidden="true"
                style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: '#64748b' }}
              />
              <input
                type="search"
                value={productSearch}
                onChange={(e) => setProductSearch(e.target.value)}
                placeholder="Buscar por nombre o descripción..."
                aria-label="Buscar productos por nombre o descripción"
                style={{ width: '100%', boxSizing: 'border-box', padding: '0.75rem 0.75rem 0.75rem 2.5rem', border: '1px solid #cbd5e1', borderRadius: '10px' }}
              />
            </div>
            {products.length === 0 ? (
              <p className="muted">Aún no hay productos. Añade el primero.</p>
            ) : filteredProducts.length === 0 ? (
              <p className="muted">No se encontraron productos que coincidan con “{productSearch}”.</p>
            ) : (
              filteredProducts.map((p) => (
                <article className="admin-product-row" key={p.id}>
                  <div className="admin-row-image">
                    {p.image_url ? <img src={p.image_url} alt="" /> : <Package size={20} />}
                  </div>
                  <div className="admin-row-content">
                    <strong>{p.name}</strong>
                    <span>
                      ${Number(p.price).toFixed(2)} USD · Stock: {p.stock}
                    </span>
                    <small className={p.available && p.stock > 0 ? 'status-good' : 'status-off'}>
                      {p.available && p.stock > 0 ? 'Disponible' : 'No disponible'}
                    </small>
                  </div>
                  <button
                    className="icon-button"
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
                    ✎
                  </button>
                  <button
                    className="icon-button danger"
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
  <div className="form-card category-manager">
    <h2>Gestionar categorías</h2>
    <p className="muted">
      Crea las categorías que necesites y usa las flechas para definir el orden en que
      aparecerán en la tienda. Las primeras de la lista serán las primeras que vea el cliente.
    </p>

    <form className="inline-form" onSubmit={addCategory}>
      <input
        required
        value={newCategory}
        onChange={(e) => setNewCategory(e.target.value)}
        placeholder="Nombre de la categoría"
      />
      <button className="button button-primary">
        <Plus size={16} /> Crear
      </button>
    </form>

    {[...categories]
      .sort((a, b) => a.position - b.position)
      .map((c, index, arr) => (
        <div className="category-row" key={c.id}>
          {editingCategoryId === c.id ? (
            // --- Modo edición ---
            <div className="category-edit">
              <input
                autoFocus
                value={editingCategoryName}
                onChange={(e) => setEditingCategoryName(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') saveCategoryName(c.id);
                  if (e.key === 'Escape') cancelEditCategory();
                }}
                aria-label={`Nuevo nombre para ${c.name}`}
              />
              <button
                className="button button-primary"
                type="button"
                onClick={() => saveCategoryName(c.id)}
              >
                Guardar
              </button>
              <button
                className="button button-outline"
                type="button"
                onClick={cancelEditCategory}
              >
                Cancelar
              </button>
            </div>
          ) : (
            // --- Modo lectura ---
            <>
              <span>{c.name}</span>

              <div className="category-actions">
                <button
                  className="icon-button"
                  onClick={() => startEditCategory(c)}
                  aria-label={`Editar ${c.name}`}
                  title="Editar nombre"
                >
                  ✎
                </button>
                <button
                  className="icon-button"
                  onClick={() => moveCategory(c.id, 'up')}
                  disabled={index === 0}
                  aria-label={`Subir ${c.name}`}
                  title="Subir"
                >
                  ↑
                </button>
                <button
                  className="icon-button"
                  onClick={() => moveCategory(c.id, 'down')}
                  disabled={index === arr.length - 1}
                  aria-label={`Bajar ${c.name}`}
                  title="Bajar"
                >
                  ↓
                </button>
                <button
                  className="icon-button danger"
                  onClick={() => deleteCategory(c.id)}
                  aria-label={`Eliminar categoría ${c.name}`}
                >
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
        <form className="form-card settings-form" onSubmit={saveSettings}>
          <h2>Información general de la tienda</h2>

          <label>
            Número de WhatsApp (con código de país, solo números)
            <input
              required
              value={settings.whatsapp}
              onChange={(e) => setSettings({ ...settings, whatsapp: e.target.value })}
            />
          </label>

          <label>
            Dirección fija de recogida
            <textarea
              required
              rows={2}
              value={settings.pickup_address}
              onChange={(e) => setSettings({ ...settings, pickup_address: e.target.value })}
            />
          </label>

          <label>
            Tarifa fija de domicilio (USD)
            <input
              required
              type="number"
              min="0"
              step="0.01"
              value={settings.delivery_fee}
              onChange={(e) => setSettings({ ...settings, delivery_fee: Number(e.target.value) })}
            />
          </label>

          <label>
            Detalles de domicilios
            <textarea
              rows={4}
              value={settings.delivery_description}
              onChange={(e) => setSettings({ ...settings, delivery_description: e.target.value })}
            />
          </label>

          <label>
            Métodos de pago
            <textarea
              rows={5}
              value={settings.payment_methods}
              onChange={(e) => setSettings({ ...settings, payment_methods: e.target.value })}
              placeholder="Describe aquí los métodos de pago aceptados"
            />
          </label>

          <button className="button button-primary">
            <Save size={16} /> Guardar configuración
          </button>
        </form>
      )}
    </section>
  );
}