// Belirsizlik etiketlerinin (K26) ekrandaki tek görünümü. Bir kuralın, verinin
// ya da ekranın kesinleşmemiş olduğunu kullanıcıya her yerde aynı biçimde
// gösterir. Etiket adları belgelerdekiyle birebir aynıdır.

export type EtiketTuru = 'VARSAYIM' | 'ACIK' | 'TASLAK';

const GORUNUM: Record<EtiketTuru, { metin: string; renk: string; aciklama: string }> = {
  VARSAYIM: {
    metin: 'VARSAYIM (DOĞRULANMALI)',
    renk: 'bg-amber-100 text-amber-900 ring-amber-300',
    aciklama: 'Geçici bir seçim yapıldı; kodda tek yerde duruyor, müşteri onayı bekliyor.',
  },
  ACIK: {
    metin: 'AÇIK',
    renk: 'bg-red-100 text-red-900 ring-red-300',
    aciklama: 'Kural bilinmiyor; bu konuya dayanan hesap yapılmaz.',
  },
  TASLAK: {
    metin: 'TASLAK VERİ',
    renk: 'bg-slate-200 text-slate-800 ring-slate-300',
    aciklama: 'Kurgusal örnek veri; gerçek üretici ya da fiyat değildir.',
  },
};

export function Etiket({ tur }: { tur: EtiketTuru }) {
  const g = GORUNUM[tur];
  return (
    <span
      title={g.aciklama}
      className={`inline-block rounded px-1.5 py-0.5 text-xs font-semibold ring-1 ${g.renk}`}
    >
      {g.metin}
    </span>
  );
}

/** Etiketlerin ne anlama geldiğini gösteren küçük açıklama listesi. */
export function EtiketAciklamasi() {
  return (
    <ul className="space-y-1 text-sm text-slate-700">
      {(Object.keys(GORUNUM) as EtiketTuru[]).map((tur) => (
        <li key={tur} className="flex items-start gap-2">
          <Etiket tur={tur} />
          <span>{GORUNUM[tur].aciklama}</span>
        </li>
      ))}
    </ul>
  );
}
