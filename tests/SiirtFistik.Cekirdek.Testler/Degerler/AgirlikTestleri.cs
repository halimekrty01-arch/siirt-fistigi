using System.Globalization;
using SiirtFistik.Cekirdek.Degerler;

namespace SiirtFistik.Cekirdek.Testler.Degerler;

/// <summary><see cref="Agirlik"/> tipinin kurallarını kanıtlayan testler (K21).</summary>
public class AgirlikTestleri
{
    private static decimal D(string metin) => decimal.Parse(metin, CultureInfo.InvariantCulture);

    [Theory]
    [InlineData("1.2345")]
    [InlineData("0.0001")]
    public void Kg_UctenFazlaOndaliktaHataVerir(string kg)
    {
        Assert.Throws<ArgumentException>(() => Agirlik.Kg(D(kg)));
    }

    [Theory]
    [InlineData("1234.567")]
    [InlineData("1234.5")]
    [InlineData("0")]
    [InlineData("-2.250")]
    public void Kg_EnFazlaUcOndalikliDegeriKabulEder(string kg)
    {
        Assert.Equal(D(kg), Agirlik.Kg(D(kg)).Kilogram);
    }

    [Theory]
    [InlineData("1.0005", "1.001")]
    [InlineData("1.0004", "1.000")]
    [InlineData("-0.0005", "-0.001")] // sıfırdan uzağa
    [InlineData("154.320875", "154.321")]
    public void Yuvarla_YarimGramiSifirdanUzagaYuvarlar(string girdi, string beklenen)
    {
        Assert.Equal(Agirlik.Kg(D(beklenen)), Agirlik.Yuvarla(D(girdi)));
    }

    [Theory]
    [InlineData("1234.567", 1234567L)]
    [InlineData("0.001", 1L)]
    [InlineData("-2.25", -2250L)]
    public void Gram_GidisDonusKayipsizdir(string kg, long gram)
    {
        var agirlik = Agirlik.Kg(D(kg));

        Assert.Equal(gram, agirlik.Gram);
        Assert.Equal(agirlik, Agirlik.Gramdan(gram));
    }

    [Theory]
    [InlineData("1234.567", "12.50", "154.321")] // 154,320875 → 154,321
    [InlineData("1000", "7", "70")]
    [InlineData("1000", "0", "0")]
    [InlineData("1000", "100", "1000")]
    public void Yuzdesi_OranKadariniGramaYuvarlar(string kg, string yuzde, string beklenen)
    {
        var sonuc = Agirlik.Kg(D(kg)).Yuzdesi(Oran.Yuzde(D(yuzde)));

        Assert.Equal(Agirlik.Kg(D(beklenen)), sonuc);
    }

    [Fact]
    public void ToplamaCikarma_KesinVeNegatifSerbest()
    {
        var brut = Agirlik.Kg(1250.5m);
        var dara = Agirlik.Kg(12.75m);

        Assert.Equal(Agirlik.Kg(1237.75m), brut - dara);
        Assert.Equal(Agirlik.Kg(-1237.75m), dara - brut);
        Assert.Equal(Agirlik.Kg(1263.25m), brut + dara);
    }

    [Fact]
    public void Topla_ListeyiToplar_BosListeSifirdir()
    {
        var liste = new[] { Agirlik.Kg(100.001m), Agirlik.Kg(200.002m) };

        Assert.Equal(Agirlik.Kg(300.003m), Agirlik.Topla(liste));
        Assert.Equal(Agirlik.Sifir, Agirlik.Topla([]));
    }

    [Fact]
    public void Karsilastirma_KilogramaGoreYapilir()
    {
        var az = Agirlik.Kg(0.999m);
        var cok = Agirlik.Kg(1m);

        Assert.True(az < cok);
        Assert.True(cok >= Agirlik.Kg(1.000m));
        Assert.True(az.CompareTo(cok) < 0);
    }

    [Fact]
    public void ToString_KulturdenBagimsizVeUcOndalikli()
    {
        var onceki = CultureInfo.CurrentCulture;
        try
        {
            CultureInfo.CurrentCulture = new CultureInfo("tr-TR");

            Assert.Equal("1234.500 kg", Agirlik.Kg(1234.5m).ToString());
            Assert.Equal("0.000 kg", default(Agirlik).ToString());
        }
        finally
        {
            CultureInfo.CurrentCulture = onceki;
        }
    }
}
