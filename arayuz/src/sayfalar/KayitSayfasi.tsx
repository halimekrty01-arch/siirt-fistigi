// Gereksinim ve Belirsizlik Kaydı ekranı (K25, K42): docs/*.md belgelerini
// olduğu gibi gösterir. Belgeler KOPYALANMAZ: Vite derlerken (ve geliştirmede
// her kayıtta) dosyaları doğrudan proje kökündeki docs/ klasöründen okur.
// Belgeyi değiştirmek için dosyayı düzenleyin; bu ekran yalnızca okur.
//
// Burada hiçbir sayım ya da hesap yok: özetler belgelerin kendi tablolarında.
// Yalnızca gösterim eklenir: başlıklara bağlantı adresi, "VARSAYIM
// (DOĞRULANMALI)" ve "AÇIK" ifadelerine diğer ekranlardaki etiket görünümü,
// belgeler arası bağlantıların uygulama içinde açılması, ```mermaid
// bloklarının çizim olarak gösterilmesi (kapsam diyagramı, C4, durum makinesi).

import { useEffect, useMemo, type ReactNode } from 'react';
import Markdown, { type Components } from 'react-markdown';
import remarkGfm from 'remark-gfm';
import { Link, useLocation, useSearchParams } from 'react-router';
import { Etiket, type EtiketTuru } from '../bilesenler/Etiket';
import { MermaidCizim } from '../bilesenler/MermaidCizim';
import { SayfaIkonu } from '../bilesenler/Gorsel';

// ---------------------------------------------------------------- belgeler

/** docs/ altındaki her .md dosyasının ham metni; anahtar dosya yolu. */
const DOSYALAR = import.meta.glob('../../../docs/*.md', { query: '?raw', import: 'default', eager: true }) as Record<
  string,
  string
>;

/**
 * Makinece okunabilir API sözleşmesi (Hafta 9). docs/openapi.json, API
 * Sözleşmesi belgesinden üretilir (`npm run openapi`); burada yalnızca
 * indirilir, kopyası tutulmaz.
 */
const OPENAPI = (Object.values(
  import.meta.glob('../../../docs/openapi.json', { query: '?raw', import: 'default', eager: true }),
)[0] ?? null) as string | null;

function openapiIndir() {
  if (!OPENAPI) return;
  const adres = URL.createObjectURL(new Blob([OPENAPI], { type: 'application/json' }));
  const a = document.createElement('a');
  a.href = adres;
  a.download = 'openapi.json';
  a.click();
  URL.revokeObjectURL(adres);
}

/** Sekme sırası ve adları. Listede olmayan yeni bir belge sona eklenir. */
const SIRA: { ad: string; baslik: string }[] = [
  { ad: 'ARA_TESLIM', baslik: 'Ara Teslim (Hafta 9)' },
  { ad: 'CALISTIRMA_VE_DAGITIM', baslik: 'Çalıştırma ve Dağıtım' },
  { ad: 'BELIRSIZLIK_KAYDI', baslik: 'Belirsizlik Kaydı' },
  { ad: 'GEREKSINIMLER', baslik: 'Gereksinimler' },
  { ad: 'KARARLAR', baslik: 'Kararlar' },
  { ad: 'ONCELIKLENDIRME', baslik: 'Önceliklendirme' },
  { ad: 'PAYDASLAR', baslik: 'Paydaşlar' },
  { ad: 'KAPSAM_VE_SENARYOLAR', baslik: 'Kapsam ve Senaryolar' },
  { ad: 'KABUL_KRITERLERI', baslik: 'Kabul Kriterleri' },
  { ad: 'DURUM_VE_SOZLESMELER', baslik: 'Durumlar ve Sözleşmeler' },
  { ad: 'MIMARI', baslik: 'Mimari' },
  { ad: 'VERI_MODELI', baslik: 'Veri Modeli' },
  { ad: 'API_SOZLESMESI', baslik: 'API Sözleşmesi' },
  { ad: 'SAVUNMA_REHBERI', baslik: 'Savunma Rehberi' },
  { ad: 'SAVUNMA_SORU_BANKASI', baslik: 'Savunma Soru Bankası' },
  { ad: 'PROMPT_KAYDI', baslik: 'Prompt Kaydı' },
];

const BELGELER: { ad: string; baslik: string; metin: string }[] = (() => {
  const metinler = new Map(Object.entries(DOSYALAR).map(([yol, metin]) => [yol.split('/').pop()!.replace(/\.md$/, ''), metin]));
  const sirali = SIRA.filter((b) => metinler.has(b.ad));
  const digerleri = [...metinler.keys()].filter((ad) => !SIRA.some((b) => b.ad === ad)).sort().map((ad) => ({ ad, baslik: ad }));
  return [...sirali, ...digerleri].map((b) => ({ ...b, metin: metinler.get(b.ad)! }));
})();

// ---------------------------------------------------------------- başlık adresleri

/**
 * Başlığın bağlantı adresi. Kayıt numarasıyla başlayan başlık kısa adres alır
 * (S30 → "s30", K41 → "k41", Gİ-21 → "gi-21"); diğerleri GitHub'ın
 * yöntemine yakın: küçük harf, noktalama atılır, boşluk tire olur. Kaynak
 * metinden (içindekiler) ve ekrandaki metinden aynı sonucu verir.
 */
function baslikAdresi(metin: string): string {
  const kod = metin.trim().match(/^(S\d+|K\d+|Gİ-\d+)(?![\p{L}\p{N}])/u);
  if (kod?.[1]) return kod[1].replace('İ', 'i').toLowerCase();
  return metin
    .toLowerCase()
    .replace(/\u0307/g, '')
    .replace(/[^\p{L}\p{N}\s-]/gu, '')
    .trim()
    .replace(/\s/g, '-');
}

/** Ekrandaki başlığın düz metni (kod, kalın yazı vb. içinden). */
function duzMetin(dugum: unknown): string {
  if (!dugum || typeof dugum !== 'object') return '';
  const d = dugum as { type?: string; value?: string; children?: unknown[] };
  if (d.type === 'text') return d.value ?? '';
  return (d.children ?? []).map(duzMetin).join('');
}

interface IcindekilerSatiri {
  duzey: 2 | 3;
  metin: string;
  adres: string;
}

/** İçindekiler: kod blokları dışındaki "## " ve "### " satırları. */
function icindekiler(metin: string): IcindekilerSatiri[] {
  const satirlar: IcindekilerSatiri[] = [];
  let kodBlogunda = false;
  for (const satir of metin.split('\n')) {
    if (satir.startsWith('```')) kodBlogunda = !kodBlogunda;
    const m = !kodBlogunda && satir.match(/^(#{2,3}) (.+)$/);
    if (m && m[1] && m[2]) {
      const yazi = m[2].replace(/[`*_]/g, '');
      satirlar.push({ duzey: m[1].length as 2 | 3, metin: yazi, adres: baslikAdresi(yazi) });
    }
  }
  return satirlar;
}

// ---------------------------------------------------------------- etiketler

const ETIKET_DESENI = /VARSAYIM \(DOĞRULANMALI\)|(?<![\p{L}\p{N}])AÇIK(?![\p{L}\p{N}])/gu;

interface MdDugumu {
  type: string;
  value?: string;
  children?: MdDugumu[];
  data?: { hName?: string; hProperties?: Record<string, string> };
}

/**
 * Metindeki "VARSAYIM (DOĞRULANMALI)" ve "AÇIK" ifadelerini etiket düğümüne
 * çevirir (yalnızca düz metin; kod içindekilere dokunmaz). Metin aynen kalır,
 * yalnızca görünümü değişir.
 */
function etiketleriIsaretle() {
  return (agac: MdDugumu) => {
    const gez = (d: MdDugumu) => {
      if (!d.children) return;
      d.children = d.children.flatMap((c): MdDugumu[] => {
        if (c.type !== 'text' || !c.value) {
          gez(c);
          return [c];
        }
        const parcalar: MdDugumu[] = [];
        let son = 0;
        for (const m of c.value.matchAll(ETIKET_DESENI)) {
          if (m.index > son) parcalar.push({ type: 'text', value: c.value.slice(son, m.index) });
          const tur: EtiketTuru = m[0] === 'AÇIK' ? 'ACIK' : 'VARSAYIM';
          parcalar.push({
            type: 'etiket',
            data: { hName: 'span', hProperties: { dataEtiket: tur } },
            children: [{ type: 'text', value: m[0] }],
          });
          son = m.index + m[0].length;
        }
        if (parcalar.length === 0) return [c];
        if (son < c.value.length) parcalar.push({ type: 'text', value: c.value.slice(son) });
        return parcalar;
      });
    };
    gez(agac);
  };
}

// ---------------------------------------------------------------- görünüm

function baslik(Etiketi: 'h1' | 'h2' | 'h3' | 'h4') {
  return function Baslik({ node, children }: { node?: unknown; children?: ReactNode }) {
    return <Etiketi id={baslikAdresi(duzMetin(node))} className="scroll-mt-4">{children}</Etiketi>;
  };
}

/**
 * Aynı belgenin bir bölümüne bağlantı (içindekiler, "#soru-9-zaman").
 * Yalnızca `hash` verilirse adres `?belge=` parametresini kaybeder ve ilk
 * belgeye dönülür; bu yüzden şu anki `search` korunur.
 */
function AyniBelgedeBaglanti({ hash, children }: { hash: string; children: ReactNode }) {
  const { search } = useLocation();
  return <Link to={{ search, hash }}>{children}</Link>;
}

const BILESENLER: Components = {
  h1: baslik('h1'),
  h2: baslik('h2'),
  h3: baslik('h3'),
  h4: baslik('h4'),
  pre({ node, children, ...geri }) {
    // ```mermaid bloğu: <pre><code class="language-mermaid">…</code></pre>
    const kod = (node?.children ?? [])[0] as { tagName?: string; properties?: { className?: unknown }; children?: { value?: string }[] } | undefined;
    const sinif = kod?.properties?.className;
    if (kod?.tagName === 'code' && Array.isArray(sinif) && sinif.includes('language-mermaid')) {
      return <MermaidCizim kod={(kod.children ?? []).map((c) => c.value ?? '').join('').trim()} />;
    }
    return <pre {...geri}>{children}</pre>;
  },
  span({ node, children, ...geri }) {
    const tur = (node?.properties as Record<string, unknown> | undefined)?.dataEtiket;
    if (tur === 'ACIK' || tur === 'VARSAYIM') return <Etiket tur={tur} />;
    return <span {...geri}>{children}</span>;
  },
  a({ href, children }) {
    // Başka bir belgeye bağlantı (BELIRSIZLIK_KAYDI.md#s30) uygulama içinde açılır.
    const belge = href?.match(/^(?:\.\/)?([A-Z_]+)\.md(#.*)?$/);
    if (belge && BELGELER.some((b) => b.ad === belge[1])) {
      return <Link to={`/kayit?belge=${belge[1]}${belge[2] ?? ''}`}>{children}</Link>;
    }
    if (href?.startsWith('#')) return <AyniBelgedeBaglanti hash={href}>{children}</AyniBelgedeBaglanti>;
    if (href && /^https?:/.test(href)) return <a href={href} target="_blank" rel="noreferrer">{children}</a>;
    // Repodaki başka bir dosya (kaynak kod vb.): uygulamada açılamaz, adı gösterilir.
    return <span title={href}>{children}</span>;
  },
};

/** Tailwind'de hazır yazı biçimi yok; belge öğelerinin görünümü burada. */
const BELGE_GORUNUMU = [
  'min-w-0 text-sm leading-relaxed text-slate-800',
  '[&_h1]:mb-3 [&_h1]:text-2xl [&_h1]:font-semibold',
  '[&_h2]:mt-8 [&_h2]:mb-2 [&_h2]:border-b [&_h2]:border-slate-200 [&_h2]:pb-1 [&_h2]:text-xl [&_h2]:font-semibold',
  '[&_h3]:mt-6 [&_h3]:mb-2 [&_h3]:text-base [&_h3]:font-semibold',
  '[&_h4]:mt-4 [&_h4]:mb-1 [&_h4]:font-semibold',
  '[&_p]:my-2 [&_ul]:my-2 [&_ul]:list-disc [&_ul]:pl-6 [&_ol]:my-2 [&_ol]:list-decimal [&_ol]:pl-6 [&_li]:my-0.5',
  '[&_a]:text-emerald-700 [&_a]:underline',
  '[&_code]:rounded [&_code]:bg-slate-100 [&_code]:px-1 [&_code]:text-[0.85em]',
  '[&_pre]:my-2 [&_pre]:overflow-x-auto [&_pre]:rounded [&_pre]:bg-slate-100 [&_pre]:p-3 [&_pre_code]:bg-transparent [&_pre_code]:p-0',
  '[&_blockquote]:my-2 [&_blockquote]:border-l-4 [&_blockquote]:border-slate-300 [&_blockquote]:pl-3 [&_blockquote]:text-slate-600',
  '[&_table]:my-3 [&_table]:block [&_table]:max-w-full [&_table]:overflow-x-auto [&_table]:border-collapse',
  '[&_th]:border [&_th]:border-slate-300 [&_th]:bg-slate-50 [&_th]:px-2 [&_th]:py-1 [&_th]:text-left',
  '[&_td]:border [&_td]:border-slate-200 [&_td]:px-2 [&_td]:py-1 [&_td]:align-top',
  '[&_hr]:my-6 [&_del]:text-slate-400',
].join(' ');

// ---------------------------------------------------------------- sayfa

export function KayitSayfasi() {
  const [params, setParams] = useSearchParams();
  const konum = useLocation();
  const belge = BELGELER.find((b) => b.ad === params.get('belge')) ?? BELGELER[0];
  const liste = useMemo(() => (belge ? icindekiler(belge.metin) : []), [belge]);

  // Adresteki #s30 gibi bölüme kaydır (belge değişince en üste).
  useEffect(() => {
    const hedef = konum.hash ? document.getElementById(decodeURIComponent(konum.hash.slice(1))) : null;
    if (hedef) hedef.scrollIntoView();
    else window.scrollTo(0, 0);
  }, [belge, konum.hash]);

  if (!belge) return <p role="alert">docs/ klasöründe belge bulunamadı.</p>;

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        <SayfaIkonu yol="/kayit" />
        <h2 className="sayfa-basligi">Gereksinim ve Belirsizlik Kaydı</h2>
      </div>
      <p className="text-sm text-slate-600">
        Proje belgeleri, <code>docs/</code> klasöründeki dosyalardan olduğu gibi. Bu ekran yalnızca okur; değişiklik
        dosyada yapılır ve buraya kendiliğinden yansır.
      </p>

      <div className="flex flex-wrap gap-2" role="tablist">
        {BELGELER.map((b) => (
          <button key={b.ad} type="button" role="tab" aria-selected={b.ad === belge.ad} onClick={() => setParams({ belge: b.ad })}
            className={`rounded px-3 py-1.5 text-sm ${b.ad === belge.ad ? 'bg-emerald-700 text-white' : 'border border-slate-300 bg-white hover:bg-slate-50'}`}>
            {b.baslik}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[16rem_minmax(0,1fr)]">
        <nav aria-label="İçindekiler" className="kart p-3 text-sm lg:sticky lg:top-4 lg:max-h-[calc(100vh-2rem)] lg:self-start lg:overflow-y-auto">
          <p className="mb-2 font-semibold">İçindekiler</p>
          <ul className="space-y-0.5">
            {liste.map((s, i) => (
              <li key={`${i}-${s.adres}`} className={s.duzey === 3 ? 'pl-3 text-slate-600' : 'font-medium'}>
                <Link to={{ search: `?belge=${belge.ad}`, hash: s.adres }} className="block truncate hover:text-emerald-700" title={s.metin}>
                  {s.metin}
                </Link>
              </li>
            ))}
          </ul>
        </nav>
        <article className={`kart p-6 ${BELGE_GORUNUMU}`}>
          <p className="mb-4 text-xs text-slate-500">Kaynak: <code>docs/{belge.ad}.md</code></p>
          {belge.ad === 'API_SOZLESMESI' && OPENAPI && (
            <div className="mb-4 flex flex-wrap items-center gap-3 rounded border border-emerald-200 bg-emerald-50 p-3 text-sm">
              <button type="button" onClick={openapiIndir} className="rounded-lg bg-emerald-700 px-3 py-1.5 font-medium text-white hover:bg-emerald-800">
                openapi.json indir
              </button>
              <span className="text-slate-700">
                Makinece okunabilir sözleşme (OpenAPI 3.1): bu belgeden üretilir, elle düzenlenmez.
              </span>
            </div>
          )}
          <Markdown remarkPlugins={[remarkGfm, etiketleriIsaretle]} components={BILESENLER}>
            {belge.metin}
          </Markdown>
        </article>
      </div>
    </div>
  );
}
