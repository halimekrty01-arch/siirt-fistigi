using System.Globalization;
using SiirtFistik.Cekirdek.Degerler;

namespace SiirtFistik.Cekirdek.Testler.Degerler;

/// <summary><see cref="Oran"/> tipinin kurallarını kanıtlayan testler (K21).</summary>
public class OranTestleri
{
    private static decimal D(string metin) => decimal.Parse(metin, CultureInfo.InvariantCulture);

    [Theory]
    [InlineData("12.345")]
    [InlineData("0.001")]
    public void Yuzde_IkidenFazlaOndaliktaHataVerir(string yuzde)
    {
        Assert.Throws<ArgumentException>(() => Oran.Yuzde(D(yuzde)));
    }

    [Theory]
    [InlineData("-0.01")]
    [InlineData("100.01")]
    [InlineData("-50")]
    public void Yuzde_SifirIleYuzArasiDisindaHataVerir(string yuzde)
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => Oran.Yuzde(D(yuzde)));
    }

    [Theory]
    [InlineData("0")]
    [InlineData("100")]
    [InlineData("12.5")]
    [InlineData("0.01")]
    public void Yuzde_SinirDegerleriVeAraDegerleriKabulEder(string yuzde)
    {
        Assert.Equal(D(yuzde), Oran.Yuzde(D(yuzde)).YuzdeDegeri);
    }

    [Theory]
    [InlineData("12.50", 1250L)]
    [InlineData("0", 0L)]
    [InlineData("100", 10000L)]
    [InlineData("0.01", 1L)]
    public void BazPuan_GidisDonusKayipsizdir(string yuzde, long bazPuan)
    {
        var oran = Oran.Yuzde(D(yuzde));

        Assert.Equal(bazPuan, oran.BazPuan);
        Assert.Equal(oran, Oran.BazPuandan(bazPuan));
    }

    [Fact]
    public void BazPuandan_BozukVeritabaniDegeriniReddeder()
    {
        // 10001 baz puan = %100,01: veritabanından gelse bile kabul edilmez.
        Assert.Throws<ArgumentOutOfRangeException>(() => Oran.BazPuandan(10001L));
    }

    [Fact]
    public void Esitlik_OlcekFarkiOnemsizdir()
    {
        Assert.Equal(Oran.Yuzde(12.5m), Oran.Yuzde(12.50m));
        Assert.Equal("%12.50", Oran.Yuzde(12.5m).ToString());
    }
}
