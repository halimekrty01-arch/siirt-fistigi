using System.Globalization;
using SiirtFistik.Cekirdek.Degerler;

namespace SiirtFistik.Cekirdek.Testler.Degerler;

/// <summary><see cref="BirimFiyat"/> tipinin kurallarını kanıtlayan testler (K21).</summary>
public class BirimFiyatTestleri
{
    private static decimal D(string metin) => decimal.Parse(metin, CultureInfo.InvariantCulture);

    [Fact]
    public void TLKg_IkidenFazlaOndaliktaHataVerir()
    {
        Assert.Throws<ArgumentException>(() => BirimFiyat.TLKg(285.505m));
    }

    [Theory]
    [InlineData("0")]
    [InlineData("-0.01")]
    [InlineData("-285.50")]
    public void TLKg_SifirVeyaEksiFiyattaHataVerir(string fiyat)
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => BirimFiyat.TLKg(D(fiyat)));
    }

    [Theory]
    [InlineData("285.50", 28550L)]
    [InlineData("0.01", 1L)]
    [InlineData("300", 30000L)]
    public void KurusKg_GidisDonusKayipsizdir(string fiyat, long kurusKg)
    {
        var birimFiyat = BirimFiyat.TLKg(D(fiyat));

        Assert.Equal(kurusKg, birimFiyat.KurusKg);
        Assert.Equal(birimFiyat, BirimFiyat.KurusKgdan(kurusKg));
    }

    [Fact]
    public void KurusKgdan_SifirDegeriniReddeder()
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => BirimFiyat.KurusKgdan(0L));
    }

    [Theory]
    [InlineData("123.456", "285.50", "35246.69")] // K15 örneği: 35.246,688 → 35.246,69
    [InlineData("1", "285.50", "285.50")]
    [InlineData("0.001", "0.01", "0.00")]          // 0,00001 TL → 0,00
    [InlineData("0.5", "0.01", "0.01")]            // 0,005 → yarım kuruş yukarı
    [InlineData("0", "285.50", "0")]
    public void Carpim_FisTutariniKurusaBirKezYuvarlar(string kg, string fiyat, string beklenen)
    {
        var tutar = Agirlik.Kg(D(kg)) * BirimFiyat.TLKg(D(fiyat));

        Assert.Equal(Para.TL(D(beklenen)), tutar);
    }

    [Fact]
    public void Carpim_IkiYonuAyniSonucuVerir()
    {
        var agirlik = Agirlik.Kg(123.456m);
        var fiyat = BirimFiyat.TLKg(285.50m);

        Assert.Equal(agirlik * fiyat, fiyat * agirlik);
    }

    [Fact]
    public void ToString_KulturdenBagimsiz()
    {
        var onceki = CultureInfo.CurrentCulture;
        try
        {
            CultureInfo.CurrentCulture = new CultureInfo("tr-TR");

            Assert.Equal("285.50 TL/kg", BirimFiyat.TLKg(285.5m).ToString());
        }
        finally
        {
            CultureInfo.CurrentCulture = onceki;
        }
    }
}
