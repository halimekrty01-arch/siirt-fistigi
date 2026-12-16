using System.Globalization;

namespace SiirtFistik.Cekirdek.Degerler;

/// <summary>
/// Türk lirası cinsinden bir para tutarı (K10, K20).
///
/// Değişmez kural: bir <see cref="Para"/> her zaman EN FAZLA 2 ondalıklıdır
/// (kuruş). Sistemde 12,345 TL diye bir Para var olamaz. Bir değer Para'ya
/// yalnızca iki kapıdan girer:
///   - <see cref="TL"/>       : katı; dışarıdan gelen tutarlar için.
///   - <see cref="Yuvarla"/>  : hesap sonuçları için; yuvarlama kuralının TEK yeri.
/// Ara hesaplar (ör. ağırlık × fiyat = 35.246,688) Para değil, düz decimal kalır.
///
/// Negatif tutara izin verilir; "net ödeme eksi olamaz" gibi kurallar iş
/// kuralıdır ve hesaplayıcılarda durur.
/// </summary>
public readonly record struct Para : IComparable<Para>
{
    private const int OndalikBasamak = 2;

    /// <summary>
    /// VARSAYIM (DOĞRULANMALI) — K5, S9: yarım kuruş sıfırdan uzağa yuvarlanır
    /// (0,005 → 0,01; -0,005 → -0,01). Kural değişirse yalnızca bu satır değişir.
    /// </summary>
    private const MidpointRounding YuvarlamaKurali = MidpointRounding.AwayFromZero;

    /// <summary>Sıfır TL.</summary>
    public static readonly Para Sifir = new(0m);

    /// <summary>TL cinsinden tutar; her zaman tam 2 ondalık ölçekli (1,5 → 1,50).</summary>
    public decimal Tutar { get; }

    /// <summary>Tutarın kuruş cinsinden değeri. Veritabanı converter'ı (K5) bunu kullanır.</summary>
    public long Kurus => decimal.ToInt64(Tutar * 100m);

    // Yapıcı gizli: Para yalnızca TL, Yuvarla ve Kurustan kapılarından oluşur.
    private Para(decimal tutar)
    {
        // "+ 0.00m" ölçeği 2'ye sabitler: 1,5 ile 1,50 aynı biçimde saklanır.
        Tutar = tutar + 0.00m;
    }

    /// <summary>
    /// Dışarıdan gelen bir tutarı Para'ya çevirir. 2'den fazla ondalık varsa
    /// sessizce yuvarlamaz, hata verir.
    /// </summary>
    /// <exception cref="ArgumentException">Tutar 2'den fazla ondalık içeriyorsa.</exception>
    public static Para TL(decimal tutar)
    {
        if (decimal.Round(tutar, OndalikBasamak) != tutar)
        {
            throw new ArgumentException(
                $"Para en fazla {OndalikBasamak} ondalıklı olabilir: " +
                tutar.ToString(CultureInfo.InvariantCulture),
                nameof(tutar));
        }

        return new Para(tutar);
    }

    /// <summary>Bir hesap sonucunu kuruşa yuvarlayarak Para'ya çevirir.</summary>
    public static Para Yuvarla(decimal tutar) =>
        new(decimal.Round(tutar, OndalikBasamak, YuvarlamaKurali));

    /// <summary>Kuruş cinsinden tam sayıdan Para oluşturur (veritabanından okuma).</summary>
    public static Para Kurustan(long kurus) => new(kurus / 100m);

    /// <summary>
    /// Bu tutarın verilen oran kadarı, kuruşa yuvarlanmış (K21). Kesintiler
    /// bununla hesaplanır: odemeBrutu.Yuzdesi(stopajOrani).
    /// Ara sonuç (ör. 10,25 × %2 = 0,205) yalnızca bu satırda yaşar.
    /// </summary>
    public Para Yuzdesi(Oran oran) => Yuvarla(Tutar * oran.Kesir);

    /// <summary>
    /// Tutarları toplar. LINQ'in Sum() metodu özel tiplerde çalışmadığı için var.
    /// Boş listenin toplamı <see cref="Sifir"/>'dır.
    /// </summary>
    public static Para Topla(IEnumerable<Para> tutarlar)
    {
        var toplam = 0m;
        foreach (var tutar in tutarlar)
        {
            toplam += tutar.Tutar;
        }

        return new Para(toplam);
    }

    // İki ondalıklı iki sayının toplamı/farkı da iki ondalıklıdır:
    // bu işlemler değişmez kuralı kendiliğinden korur, yuvarlama gerekmez.
    public static Para operator +(Para sol, Para sag) => new(sol.Tutar + sag.Tutar);

    public static Para operator -(Para sol, Para sag) => new(sol.Tutar - sag.Tutar);

    public static Para operator -(Para tutar) => new(-tutar.Tutar);

    public static bool operator <(Para sol, Para sag) => sol.Tutar < sag.Tutar;

    public static bool operator >(Para sol, Para sag) => sol.Tutar > sag.Tutar;

    public static bool operator <=(Para sol, Para sag) => sol.Tutar <= sag.Tutar;

    public static bool operator >=(Para sol, Para sag) => sol.Tutar >= sag.Tutar;

    public int CompareTo(Para diger) => Tutar.CompareTo(diger.Tutar);

    /// <summary>
    /// Kültürden bağımsız gösterim: her bilgisayarda "1234.56 TL".
    /// Bu biçim hata ayıklama ve test içindir; API'nin dış biçimini sözleşme
    /// belirler ve o iş DTO katmanında yapılır (K3).
    /// </summary>
    public override string ToString() =>
        Tutar.ToString("0.00", CultureInfo.InvariantCulture) + " TL";
}
