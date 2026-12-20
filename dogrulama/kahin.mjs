// Test kâhini (oracle): "doğru cevap ne olmalı?" sorusunu sistemden bağımsız
// cevaplar.
//
// Kurallar KOD'dan değil, belgelerden alındı:
//   docs/KABUL_KRITERLERI.md  (Gİ-05, Gİ-11, Gİ-14, Gİ-16)
//   docs/API_SOZLESMESI.md    (sayı biçimleri)
// Java kodundaki Para/Agirlik/OdemeHesaplayici'ye hiç bakılmadan, başka bir
// dilde ve başka bir yöntemle (BigInt, en küçük birim) yeniden yazıldı. İki
// bağımsız hesap aynı sonucu verirse güven artar; ikisi de aynı yanlış
// yorumu yaparsa bunu ancak müşteri cevabı gösterir (Hafta 10: test kâhini
// problemi). Kâhinin kendisi 00_kahin.test.mjs'te kabul örnekleriyle sınanır.
//
// Birimler: ağırlık gram, para kuruş, oran baz puan (%1 = 100),
// birim fiyat kuruş/kg. Hepsi BigInt; kayan nokta hiç yok (K1).

/** "1.250,5" değil; "1250,5" ya da "1250.5" → en küçük birimde BigInt. */
export function ayristir(metin, ondalik) {
  const s = String(metin).trim().replace(',', '.');
  const m = /^(-?)(\d+)(?:\.(\d+))?$/.exec(s);
  if (!m) throw new Error(`sayı değil: ${metin}`);
  const kesir = (m[3] ?? '').padEnd(ondalik, '0');
  if (kesir.length > ondalik) throw new Error(`${ondalik} ondalıktan fazla: ${metin}`);
  const deger = BigInt(m[2]) * 10n ** BigInt(ondalik) + BigInt(kesir || '0');
  return m[1] ? -deger : deger;
}

export const gram = (kg) => ayristir(kg, 3);
export const kurus = (tl) => ayristir(tl, 2);
export const bazPuan = (yuzde) => ayristir(yuzde, 2);

/** En küçük birimdeki sayıyı API'nin yazdığı biçime çevirir: 1055555n, 3 → "1055.555". */
export function yaz(deger, ondalik) {
  const eksi = deger < 0n;
  const m = (eksi ? -deger : deger).toString().padStart(ondalik + 1, '0');
  return `${eksi ? '-' : ''}${m.slice(0, -ondalik)}.${m.slice(-ondalik)}`;
}
export const kgYaz = (g) => yaz(g, 3);
export const tlYaz = (k) => yaz(k, 2);

/** pay / payda, yarım yukarı (HALF_UP) yuvarlanmış; ikisi de ≥ 0. */
export function yuvarlaBol(pay, payda) {
  if (pay < 0n || payda <= 0n) throw new Error('yuvarlaBol yalnızca eksi olmayan değerler için');
  return (2n * pay + payda) / (2n * payda);
}

/**
 * Gİ-05: nem ve yabancı madde düşümü AYNI tabandan, (brüt − dara) üzerinden;
 * zincirleme değil. Her düşüm grama ayrı yuvarlanır.
 */
export function kesinNet(brutKg, daraKg, nemYuzde, yabanciYuzde) {
  const tartimNeti = gram(brutKg) - gram(daraKg);
  const nemDusumu = yuvarlaBol(tartimNeti * bazPuan(nemYuzde), 10000n);
  const yabanciMaddeDusumu = yuvarlaBol(tartimNeti * bazPuan(yabanciYuzde), 10000n);
  return { tartimNeti, nemDusumu, yabanciMaddeDusumu, net: tartimNeti - nemDusumu - yabanciMaddeDusumu };
}

/** Gİ-11: fiş tutarı = kesin net × birim fiyat, kuruşa BİR KEZ yuvarlanır. */
export function fisTutari(netGram, birimFiyatTl) {
  return yuvarlaBol(netGram * kurus(birimFiyatTl), 1000n);
}

/** Bir tarihte (YYYY-AA-GG) geçerli kesinti oranları: başlangıç ≤ tarih ≤ bitiş (bitiş yoksa süresiz). */
export function gecerliOranlar(parametreler, tarih) {
  return parametreler.filter((p) => p.baslangic <= tarih && (p.bitis == null || tarih <= p.bitis));
}

/**
 * Gİ-14: kesintiler ödeme BRÜTÜ üzerinden, tür başına bir kez, kuruşa
 * yuvarlanır. Toplam brütü aşarsa hesap yok (null).
 */
export function kesintiler(brutKurus, oranlar) {
  const satirlar = oranlar.map((p) => ({ tur: p.tur, tutar: yuvarlaBol(brutKurus * bazPuan(p.oran), 10000n) }));
  const toplam = satirlar.reduce((t, s) => t + s.tutar, 0n);
  if (toplam > brutKurus) return null;
  return { satirlar, toplam, kalan: brutKurus - toplam };
}

/**
 * Gİ-16: avans en ESKİSİNDEN mahsup edilir (aynı gün: küçük numara önce);
 * her avanstan en çok kalanı kadar; net ödeme 0'ın altına düşmez.
 * avanslar: [{id, tarih, kalan (kuruş)}]
 */
export function mahsup(netAlacakKurus, avanslar) {
  const sirali = [...avanslar].sort((a, b) => (a.tarih === b.tarih ? a.id - b.id : a.tarih < b.tarih ? -1 : 1));
  let kalanAlacak = netAlacakKurus;
  const satirlar = [];
  for (const a of sirali) {
    if (kalanAlacak === 0n) break;
    if (a.kalan === 0n) continue;
    const tutar = a.kalan < kalanAlacak ? a.kalan : kalanAlacak;
    satirlar.push({ avansId: a.id, tutar });
    kalanAlacak -= tutar;
  }
  return { satirlar, toplam: netAlacakKurus - kalanAlacak, netOdeme: kalanAlacak };
}

/** K16 zinciri, uçtan uca: fiş tutarları → brüt → kesintiler → net alacak → mahsup → net ödeme. */
export function odeme(fisTutarlariKurus, oranlar, avanslar) {
  const brut = fisTutarlariKurus.reduce((t, x) => t + x, 0n);
  const k = kesintiler(brut, oranlar);
  if (k === null) return null;
  const m = mahsup(k.kalan, avanslar);
  return { brut, kesintiler: k.satirlar, kesintiToplami: k.toplam, netAlacak: k.kalan, mahsuplar: m.satirlar, mahsupToplami: m.toplam, netOdeme: m.netOdeme };
}
