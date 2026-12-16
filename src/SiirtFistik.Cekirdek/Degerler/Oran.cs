using System.Globalization;

namespace SiirtFistik.Cekirdek.Degerler;

/// <summary>
/// Yüzde cinsinden bir oran: nem, yabancı madde/fire, kesinti oranı (K13, K21).
///
/// Kurallar:
///   - En fazla 2 ondalık (%12,50). VARSAYIM (DOĞRULANMALI) — S5, S8, S9.
///   - 0 ile 100 arasında (ikisi dahil). VARSAYIM (DOĞRULANMALI) — S6: kalite katsayısı %100'ü
///     aşabilirse bu sınır gevşetilir ya da ayrı bir tip açılır.
///   - Oran hesapla üretilmez, hep dışarıdan gelir (ölçüm, parametre).
///     Bu yüzden yalnızca KATI kapı vardır; yuvarlayan kapı yoktur.
/// </summary>
public readonly record struct Oran
{
    private const int OndalikBasamak = 2;
    private const decimal EnAz = 0m;
    private const decimal EnCok = 100m;

    /// <summary>Yüzde değeri; %12,50 için 12.50.</summary>
    public decimal YuzdeDegeri { get; }

    /// <summary>
    /// Veritabanı değeri: baz puan (1 baz puan = %0,01). %12,50 → 1250.
    /// </summary>
    public long BazPuan => decimal.ToInt64(YuzdeDegeri * 100m);

    /// <summary>Çarpımlarda kullanılan kesir hâli; %12,50 → 0.125.</summary>
    internal decimal Kesir => YuzdeDegeri / 100m;

    private Oran(decimal yuzde)
    {
        // Ölçeği 2'ye sabitler: %12,5 ile %12,50 aynı biçimde saklanır.
        YuzdeDegeri = yuzde + 0.00m;
    }

    /// <summary>Dışarıdan gelen bir yüzdeyi Oran'a çevirir; kurala aykırıysa hata verir.</summary>
    /// <exception cref="ArgumentException">2'den fazla ondalık varsa.</exception>
    /// <exception cref="ArgumentOutOfRangeException">0–100 aralığının dışındaysa.</exception>
    public static Oran Yuzde(decimal yuzde)
    {
        if (decimal.Round(yuzde, OndalikBasamak) != yuzde)
        {
            throw new ArgumentException(
                $"Oran en fazla {OndalikBasamak} ondalıklı olabilir: %" +
                yuzde.ToString(CultureInfo.InvariantCulture),
                nameof(yuzde));
        }

        if (yuzde < EnAz || yuzde > EnCok)
        {
            throw new ArgumentOutOfRangeException(
                nameof(yuzde), yuzde, $"Oran %{EnAz} ile %{EnCok} arasında olmalıdır.");
        }

        return new Oran(yuzde);
    }

    /// <summary>
    /// Veritabanındaki baz puandan Oran oluşturur. Aynı kurallardan geçer:
    /// veritabanında bozuk bir değer varsa sessizce kabul edilmez.
    /// </summary>
    public static Oran BazPuandan(long bazPuan) => Yuzde(bazPuan / 100m);

    /// <summary>Kültürden bağımsız gösterim: "%12.50".</summary>
    public override string ToString() =>
        "%" + YuzdeDegeri.ToString("0.00", CultureInfo.InvariantCulture);
}
