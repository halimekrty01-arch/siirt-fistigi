using System.Globalization;

namespace SiirtFistik.Cekirdek.Degerler;

/// <summary>
/// Kilogram cinsinden bir ağırlık (K13, K21).
///
/// Değişmez kural: bir <see cref="Agirlik"/> her zaman EN FAZLA 3 ondalıklıdır
/// (gram). Para ile aynı kalıp; iki kapı:
///   - <see cref="Kg"/>       : katı; kantardan / dışarıdan gelen değerler için.
///   - <see cref="Yuvarla"/>  : hesap sonuçları (düşümler) için; ağırlık
///                              yuvarlamasının TEK yeri.
///
/// Negatif ağırlığa izin verilir (stok farkı, ara sonuç). "Dara brütten büyük
/// olamaz", "net ağırlık eksi olamaz" iş kuralıdır; NetAgirlikHesaplayici'de durur.
/// </summary>
public readonly record struct Agirlik : IComparable<Agirlik>
{
    private const int OndalikBasamak = 3;

    /// <summary>
    /// VARSAYIM (DOĞRULANMALI) — K16, S4, S5: yarım gram sıfırdan uzağa yuvarlanır.
    /// Para'nın kuralından bağımsızdır; S4 ve S9'a farklı cevap gelebilir.
    /// </summary>
    private const MidpointRounding YuvarlamaKurali = MidpointRounding.AwayFromZero;

    /// <summary>Sıfır kg.</summary>
    public static readonly Agirlik Sifir = new(0m);

    /// <summary>Kilogram değeri; her zaman tam 3 ondalık ölçekli (1,5 → 1,500).</summary>
    public decimal Kilogram { get; }

    /// <summary>Gram cinsinden değer. Veritabanı converter'ı (K13) bunu kullanır.</summary>
    public long Gram => decimal.ToInt64(Kilogram * 1000m);

    private Agirlik(decimal kilogram)
    {
        // "+ 0.000m" ölçeği 3'e sabitler.
        Kilogram = kilogram + 0.000m;
    }

    /// <summary>
    /// Dışarıdan gelen bir ağırlığı Agirlik'e çevirir. 3'ten fazla ondalık
    /// varsa sessizce yuvarlamaz, hata verir.
    /// </summary>
    /// <exception cref="ArgumentException">3'ten fazla ondalık varsa.</exception>
    public static Agirlik Kg(decimal kilogram)
    {
        if (decimal.Round(kilogram, OndalikBasamak) != kilogram)
        {
            throw new ArgumentException(
                $"Ağırlık en fazla {OndalikBasamak} ondalıklı (gram) olabilir: " +
                kilogram.ToString(CultureInfo.InvariantCulture),
                nameof(kilogram));
        }

        return new Agirlik(kilogram);
    }

    /// <summary>Bir hesap sonucunu grama yuvarlayarak Agirlik'e çevirir.</summary>
    public static Agirlik Yuvarla(decimal kilogram) =>
        new(decimal.Round(kilogram, OndalikBasamak, YuvarlamaKurali));

    /// <summary>Gram cinsinden tam sayıdan Agirlik oluşturur (veritabanından okuma).</summary>
    public static Agirlik Gramdan(long gram) => new(gram / 1000m);

    /// <summary>
    /// Bu ağırlığın verilen oran kadarı, grama yuvarlanmış. Düşümler (nem,
    /// yabancı madde) bununla hesaplanır: tartimNeti.Yuzdesi(nemOrani).
    /// Ara sonuç (ör. 154,320875 kg) yalnızca bu satırda yaşar.
    /// </summary>
    public Agirlik Yuzdesi(Oran oran) => Yuvarla(Kilogram * oran.Kesir);

    /// <summary>Ağırlıkları toplar; boş listenin toplamı <see cref="Sifir"/>'dır.</summary>
    public static Agirlik Topla(IEnumerable<Agirlik> agirliklar)
    {
        var toplam = 0m;
        foreach (var agirlik in agirliklar)
        {
            toplam += agirlik.Kilogram;
        }

        return new Agirlik(toplam);
    }

    // Üç ondalıklı iki sayının toplamı/farkı da üç ondalıklıdır: kural korunur.
    public static Agirlik operator +(Agirlik sol, Agirlik sag) => new(sol.Kilogram + sag.Kilogram);

    public static Agirlik operator -(Agirlik sol, Agirlik sag) => new(sol.Kilogram - sag.Kilogram);

    public static Agirlik operator -(Agirlik agirlik) => new(-agirlik.Kilogram);

    public static bool operator <(Agirlik sol, Agirlik sag) => sol.Kilogram < sag.Kilogram;

    public static bool operator >(Agirlik sol, Agirlik sag) => sol.Kilogram > sag.Kilogram;

    public static bool operator <=(Agirlik sol, Agirlik sag) => sol.Kilogram <= sag.Kilogram;

    public static bool operator >=(Agirlik sol, Agirlik sag) => sol.Kilogram >= sag.Kilogram;

    public int CompareTo(Agirlik diger) => Kilogram.CompareTo(diger.Kilogram);

    /// <summary>Kültürden bağımsız gösterim: "1234.567 kg".</summary>
    public override string ToString() =>
        Kilogram.ToString("0.000", CultureInfo.InvariantCulture) + " kg";
}
