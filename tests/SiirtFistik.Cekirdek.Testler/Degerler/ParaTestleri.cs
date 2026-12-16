using System.Globalization;
using SiirtFistik.Cekirdek.Degerler;

namespace SiirtFistik.Cekirdek.Testler.Degerler;

/// <summary>
/// <see cref="Para"/> tipinin kurallarını kanıtlayan testler (K20).
///
/// Not: xUnit'te [InlineData] niteliği decimal alamaz (C# kısıtı). Bu yüzden
/// değerler metin olarak verilir ve <see cref="D"/> ile kültürden bağımsız
/// biçimde decimal'e çevrilir.
/// </summary>
public class ParaTestleri
{
    private static decimal D(string metin) => decimal.Parse(metin, CultureInfo.InvariantCulture);

    [Fact]
    public void Toplama_KayanNoktaHatasiYapmaz()
    {
        // double ile 0.1 + 0.2 = 0.30000000000000004 olur; decimal ile tam 0.30.
        var toplam = Para.TL(0.10m) + Para.TL(0.20m);

        Assert.Equal(Para.TL(0.30m), toplam);
    }

    [Theory]
    [InlineData("12.345")]
    [InlineData("0.001")]
    [InlineData("-1.999")]
    public void TL_IkidenFazlaOndalikliTutardaHataVerir(string tutar)
    {
        Assert.Throws<ArgumentException>(() => Para.TL(D(tutar)));
    }

    [Theory]
    [InlineData("12.34")]
    [InlineData("12.3")]
    [InlineData("12")]
    [InlineData("-5.50")]
    [InlineData("0")]
    public void TL_EnFazlaIkiOndalikliTutariKabulEder(string tutar)
    {
        Assert.Equal(D(tutar), Para.TL(D(tutar)).Tutar);
    }

    [Theory]
    [InlineData("0.005", "0.01")]
    [InlineData("10.125", "10.13")]
    [InlineData("10.124", "10.12")]
    [InlineData("35246.688", "35246.69")]
    [InlineData("-0.005", "-0.01")] // sıfırdan uzağa: eksi tarafta da büyür
    [InlineData("-10.124", "-10.12")]
    public void Yuvarla_YarimKurusuSifirdanUzagaYuvarlar(string girdi, string beklenen)
    {
        Assert.Equal(Para.TL(D(beklenen)), Para.Yuvarla(D(girdi)));
    }

    [Theory]
    [InlineData("20.50", "2", "0.41")]  // S9 örneği: toplamda kesinti
    [InlineData("10.25", "2", "0.21")]  // 0,205 → yarım kuruş yukarı
    [InlineData("100", "0", "0")]
    [InlineData("100", "100", "100")]
    [InlineData("-10.25", "2", "-0.21")]
    public void Yuzdesi_OranKadariniKurusaYuvarlar(string tutar, string yuzde, string beklenen)
    {
        var sonuc = Para.TL(D(tutar)).Yuzdesi(Oran.Yuzde(D(yuzde)));

        Assert.Equal(Para.TL(D(beklenen)), sonuc);
    }

    [Fact]
    public void Cikarma_NegatifSonucaIzinVerir()
    {
        var sonuc = Para.TL(100m) - Para.TL(150.25m);

        Assert.Equal(Para.TL(-50.25m), sonuc);
        Assert.Equal(Para.TL(50.25m), -sonuc);
    }

    [Fact]
    public void Esitlik_OlcekFarkiOnemsizdir()
    {
        var a = Para.TL(1.5m);
        var b = Para.TL(1.50m);

        Assert.Equal(a, b);
        Assert.Equal(a.GetHashCode(), b.GetHashCode());
        Assert.Equal("1.50 TL", a.ToString());
        Assert.Equal("1.50 TL", b.ToString());
    }

    [Theory]
    [InlineData("12345.67", 1234567L)]
    [InlineData("0.01", 1L)]
    [InlineData("100", 10000L)]
    [InlineData("-7.05", -705L)]
    public void Kurus_GidisDonusKayipsizdir(string tutar, long kurus)
    {
        var para = Para.TL(D(tutar));

        Assert.Equal(kurus, para.Kurus);
        Assert.Equal(para, Para.Kurustan(kurus));
    }

    [Fact]
    public void Topla_ListeyiToplar()
    {
        var liste = new[] { Para.TL(10.25m), Para.TL(10.25m), Para.TL(-0.50m) };

        Assert.Equal(Para.TL(20.00m), Para.Topla(liste));
    }

    [Fact]
    public void Topla_BosListeSifirdir()
    {
        Assert.Equal(Para.Sifir, Para.Topla([]));
    }

    [Fact]
    public void Varsayilan_SifiraEsittir()
    {
        // default(Para) yapıcıyı atlar; yine de Sifir'a eşit ve "0.00 TL" olmalı.
        Assert.Equal(Para.Sifir, default(Para));
        Assert.Equal("0.00 TL", default(Para).ToString());
    }

    [Fact]
    public void Karsilastirma_TutaraGoreYapilir()
    {
        var az = Para.TL(9.99m);
        var cok = Para.TL(10m);

        Assert.True(az < cok);
        Assert.True(cok > az);
        Assert.True(az <= Para.TL(9.99m));
        Assert.True(cok >= Para.TL(10.00m));
        Assert.True(az.CompareTo(cok) < 0);
    }

    [Fact]
    public void ToString_TurkceKulturdeDeNoktaKullanir()
    {
        var onceki = CultureInfo.CurrentCulture;
        try
        {
            // Türkçe Windows'ta varsayılan ondalık ayırıcı virgüldür.
            CultureInfo.CurrentCulture = new CultureInfo("tr-TR");

            Assert.Equal("1234.56 TL", Para.TL(1234.56m).ToString());
            Assert.Equal("-0.01 TL", Para.TL(-0.01m).ToString());
        }
        finally
        {
            CultureInfo.CurrentCulture = onceki;
        }
    }
}
