using System.Globalization;

namespace SiirtFistik.Cekirdek.Degerler;

/// <summary>
/// Kilogram başına TL cinsinden fiyat (K15, K21).
///
/// Kurallar:
///   - En fazla 2 ondalık (285,50 TL/kg). VARSAYIM (DOĞRULANMALI) — S9.
///   - Sıfırdan büyük. VARSAYIM (DOĞRULANMALI): sıfır/eksi fiyat neredeyse kesin yanlış
///     giriştir ve sessizce 0 TL ödeme üretir.
///   - Fiyat hesapla üretilmez, hep dışarıdan gelir (günlük fiyat girişi):
///     yalnızca KATI kapı vardır.
///
/// Not: default(BirimFiyat) yapıcıyı atlar ve 0 TL/kg olur (C# struct kısıtı).
/// Bu yüzden fiyat yalnızca TLKg veya KurusKgdan ile oluşturulmalıdır.
/// </summary>
public readonly record struct BirimFiyat
{
    private const int OndalikBasamak = 2;

    /// <summary>TL/kg değeri; her zaman tam 2 ondalık ölçekli.</summary>
    public decimal TLKgDegeri { get; }

    /// <summary>Veritabanı değeri: kuruş/kg. 285,50 TL/kg → 28550.</summary>
    public long KurusKg => decimal.ToInt64(TLKgDegeri * 100m);

    private BirimFiyat(decimal tlKg)
    {
        TLKgDegeri = tlKg + 0.00m;
    }

    /// <summary>Dışarıdan gelen bir fiyatı BirimFiyat'a çevirir; kurala aykırıysa hata verir.</summary>
    /// <exception cref="ArgumentException">2'den fazla ondalık varsa.</exception>
    /// <exception cref="ArgumentOutOfRangeException">Fiyat sıfır veya eksiyse.</exception>
    public static BirimFiyat TLKg(decimal tlKg)
    {
        if (decimal.Round(tlKg, OndalikBasamak) != tlKg)
        {
            throw new ArgumentException(
                $"Birim fiyat en fazla {OndalikBasamak} ondalıklı olabilir: " +
                tlKg.ToString(CultureInfo.InvariantCulture),
                nameof(tlKg));
        }

        if (tlKg <= 0m)
        {
            throw new ArgumentOutOfRangeException(
                nameof(tlKg), tlKg, "Birim fiyat sıfırdan büyük olmalıdır.");
        }

        return new BirimFiyat(tlKg);
    }

    /// <summary>
    /// Veritabanındaki kuruş/kg değerinden BirimFiyat oluşturur; aynı kurallardan geçer.
    /// </summary>
    public static BirimFiyat KurusKgdan(long kurusKg) => TLKg(kurusKg / 100m);

    /// <summary>
    /// Fiş tutarı: ağırlık × birim fiyat, kuruşa BİR KEZ yuvarlanmış (K15, K16).
    /// Ara sonuç (ör. 123,456 × 285,50 = 35.246,688) yalnızca bu satırda yaşar.
    /// </summary>
    public static Para operator *(Agirlik agirlik, BirimFiyat fiyat) =>
        Para.Yuvarla(agirlik.Kilogram * fiyat.TLKgDegeri);

    /// <summary>Çarpımın ters yönü; aynı sonucu verir.</summary>
    public static Para operator *(BirimFiyat fiyat, Agirlik agirlik) => agirlik * fiyat;

    /// <summary>Kültürden bağımsız gösterim: "285.50 TL/kg".</summary>
    public override string ToString() =>
        TLKgDegeri.ToString("0.00", CultureInfo.InvariantCulture) + " TL/kg";
}
