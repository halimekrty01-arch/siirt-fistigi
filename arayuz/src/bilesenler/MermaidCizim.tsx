import { useEffect, useId, useState } from 'react';

/**
 * Belgelerdeki ```mermaid blokları (kapsam diyagramı, C4, durum makinesi)
 * çizim olarak gösterilir (Hafta 5, 6, 9: "her dış varlık ve ok etiketli mi?").
 *
 * - Kaynak yine docs/*.md'deki metindir (K25, K42); çizim yalnızca gösterim.
 * - mermaid büyük bir kütüphane: yalnız bu bileşen ekrana gelince yüklenir.
 * - Çizilemezse metin olduğu gibi gösterilir; belge hiçbir zaman boş kalmaz.
 * - "Metni göster" ile çizimin kaynağı da görülebilir (savunmada "bu çizim
 *   nereden geliyor?" sorusu için).
 */
export function MermaidCizim({ kod }: { kod: string }) {
  const kimlik = `cizim-${useId().replace(/[^a-zA-Z0-9]/g, '')}`;
  const [svg, setSvg] = useState<string | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [metinAcik, setMetinAcik] = useState(false);
  const [buyuk, setBuyuk] = useState(false);
  const [olcek, setOlcek] = useState(1);   // tam ekranda: 1 = pencereye sığdır

  useEffect(() => {
    let iptal = false;
    import('mermaid')
      .then(async ({ default: mermaid }) => {
        // useMaxWidth: false → svg gerçek boyutunu taşır; sayfada CSS ile
        // sığdırılır, tam ekranda gerçek boyutuyla gösterilir.
        mermaid.initialize({
          startOnLoad: false, securityLevel: 'strict', theme: 'neutral',
          flowchart: { useMaxWidth: false }, state: { useMaxWidth: false },
        });
        const { svg: cizilen } = await mermaid.render(kimlik, kod);
        if (!iptal) setSvg(cizilen);
      })
      .catch((e: unknown) => {
        if (!iptal) setHata(e instanceof Error ? e.message : String(e));
      });
    return () => {
      iptal = true;
    };
  }, [kod, kimlik]);

  return (
    <figure className="my-3 rounded border border-slate-200 bg-white p-3">
      {svg ? (
        // Sayfada: genişliğe sığdırılır (bütün çizim bir bakışta). Okumak için "Tam ekran": gerçek boyut, kaydırılabilir.
        <button type="button" title="Tam ekran aç" onClick={() => setBuyuk(true)} className="block w-full cursor-zoom-in">
          <span className="block [&_svg]:mx-auto [&_svg]:block [&_svg]:h-auto [&_svg]:max-w-full" dangerouslySetInnerHTML={{ __html: svg }} />
        </button>
      ) : hata ? (
        <p role="alert" className="text-xs text-amber-800">Çizim gösterilemedi; kaynak metni aşağıda. ({hata})</p>
      ) : (
        <p className="text-xs text-slate-500">Çizim hazırlanıyor…</p>
      )}
      <figcaption className="mt-2 text-xs text-slate-500">
        <button type="button" className="underline" onClick={() => setMetinAcik((a) => !a)} aria-expanded={metinAcik || !!hata}>
          {metinAcik || hata ? 'Kaynak metni gizle' : 'Kaynak metni göster'}
        </button>{' '}
        {svg && (
          <>
            {' · '}
            <button type="button" className="underline" onClick={() => setBuyuk(true)}>Tam ekran</button>
          </>
        )}{' '}
        — çizim belgedeki <code>mermaid</code> metninden üretilir.
      </figcaption>
      {buyuk && svg && (
        <div role="dialog" aria-modal="true" aria-label="Çizim, tam ekran" className="fixed inset-0 z-50 flex flex-col bg-white p-4"
          onKeyDown={(e) => e.key === 'Escape' && setBuyuk(false)}>
          <div className="mb-2 flex items-center justify-end gap-2 text-sm">
            <span className="text-slate-500">Yakınlık: %{Math.round(olcek * 100)}</span>
            <button type="button" aria-label="Uzaklaştır" className="rounded-lg border border-slate-300 px-3 py-1 hover:bg-slate-50" disabled={olcek <= 1}
              onClick={() => setOlcek((o) => Math.max(1, o - 0.5))}>−</button>
            <button type="button" aria-label="Yakınlaştır" className="rounded-lg border border-slate-300 px-3 py-1 hover:bg-slate-50" disabled={olcek >= 4}
              onClick={() => setOlcek((o) => Math.min(4, o + 0.5))}>+</button>
            <button type="button" className="rounded-lg border border-slate-300 px-3 py-1 hover:bg-slate-50" onClick={() => setOlcek(1)}>Sığdır</button>
            <button type="button" autoFocus className="rounded-lg border border-slate-300 px-3 py-1 hover:bg-slate-50" onClick={() => setBuyuk(false)}>
              Kapat (Esc)
            </button>
          </div>
          <div className="min-h-0 flex-1 overflow-auto">
            <div style={{ width: `${olcek * 100}%` }}
              className="[&_svg]:block [&_svg]:h-auto [&_svg]:w-full [&_svg]:max-w-none" dangerouslySetInnerHTML={{ __html: svg }} />
          </div>
        </div>
      )}
      {(metinAcik || hata) && (
        <pre className="mt-2 overflow-x-auto rounded bg-slate-100 p-3 text-xs"><code>{kod}</code></pre>
      )}
    </figure>
  );
}
