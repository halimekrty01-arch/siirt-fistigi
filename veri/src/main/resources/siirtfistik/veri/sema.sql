-- SQLite şeması (K43). Uygulama her açılışta çalıştırır; IF NOT EXISTS ve
-- INSERT OR IGNORE sayesinde var olan veriye dokunmaz.
--
-- Saklama birimleri (K5, K13, K15) sütun adında yazar; ondalık sayı yoktur:
--   _kurus    Para          (1234,56 TL   → 123456)
--   _gram     Agirlik       (1234,567 kg  → 1234567)
--   _baz_puan Oran          (%12,50       → 1250)
--   _kurus_kg BirimFiyat    (285,50 TL/kg → 28550)
-- Tarih 'YYYY-AA-GG', zaman 'YYYY-AA-GGTSS:DD:ss.nnnnnnnnn' metni (SqliteZaman).
--
-- Buradaki UNIQUE / FOREIGN KEY'ler iş kurallarının yerine geçmez (kurallar
-- cekirdek'te); bozuk veri yazılırsa veritabanının da reddetmesi içindir.

-- Yeni kayıt numaraları: tablo başına son verilen numara (KimlikSayaci).
CREATE TABLE IF NOT EXISTS kimlik_sayaci (
    tablo TEXT PRIMARY KEY,
    son   INTEGER NOT NULL
);
INSERT OR IGNORE INTO kimlik_sayaci (tablo, son) VALUES
    ('uretici', 0), ('kantar_fisi', 0), ('avans', 0), ('kesinti_parametresi', 0),
    ('odeme', 0), ('depo_girisi', 0), ('islem_kaydi', 0);

CREATE TABLE IF NOT EXISTS uretici (
    id          INTEGER PRIMARY KEY,
    ad_soyad    TEXT NOT NULL,
    kimlik_no   TEXT NOT NULL UNIQUE,
    kayit_turu  TEXT NOT NULL,
    telefon     TEXT,
    koy_bolge   TEXT,
    iban        TEXT
);

CREATE TABLE IF NOT EXISTS kantar_fisi (
    id                  INTEGER PRIMARY KEY,
    uretici_id          INTEGER NOT NULL REFERENCES uretici (id),
    tartim_zamani       TEXT NOT NULL,
    plaka_veya_parti_no TEXT,
    brut_gram           INTEGER NOT NULL,
    dara_gram           INTEGER NOT NULL,
    tartim_neti_gram    INTEGER NOT NULL
);

-- KantarFisi.durumGecmisi: sira 0'dan başlar, en eski durum başta.
CREATE TABLE IF NOT EXISTS fis_durum_kaydi (
    fis_id INTEGER NOT NULL REFERENCES kantar_fisi (id),
    sira   INTEGER NOT NULL,
    durum  TEXT NOT NULL,
    zaman  TEXT NOT NULL,
    PRIMARY KEY (fis_id, sira)
);

-- Birincil anahtarı tam sayı olmayan tablolarda eklenme / giriş sırası rowid'dir
-- (silme yok; SQLite yeni satıra en büyük rowid + 1 verir).
CREATE TABLE IF NOT EXISTS kalite_sinifi (
    kod   TEXT PRIMARY KEY,
    ad    TEXT NOT NULL,
    aktif INTEGER NOT NULL CHECK (aktif IN (0, 1))
);

-- Fiş başına bir analiz (K36): fis_id UNIQUE. Birincil anahtar DEĞİL: öyle
-- olsaydı rowid = fis_id olur, giriş sırası (rowid) kaybolurdu.
CREATE TABLE IF NOT EXISTS kalite_analizi (
    fis_id                       INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),
    zaman                        TEXT NOT NULL,
    kalite_sinifi_kodu           TEXT NOT NULL REFERENCES kalite_sinifi (kod),
    nem_orani_baz_puan           INTEGER NOT NULL,
    yabanci_madde_orani_baz_puan INTEGER NOT NULL,
    nem_dusumu_gram              INTEGER NOT NULL,
    yabanci_madde_dusumu_gram    INTEGER NOT NULL,
    net_gram                     INTEGER NOT NULL
);

-- Gün + sınıf başına bir fiyat (K37).
CREATE TABLE IF NOT EXISTS gunluk_fiyat (
    tarih              TEXT NOT NULL,
    kalite_sinifi_kodu TEXT NOT NULL REFERENCES kalite_sinifi (kod),
    birim_fiyat_kurus_kg INTEGER NOT NULL,
    PRIMARY KEY (tarih, kalite_sinifi_kodu)
);

-- Fiş başına bir fiyatlandırma (K37): fis_id UNIQUE (giriş sırası rowid).
CREATE TABLE IF NOT EXISTS fis_fiyati (
    fis_id               INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),
    zaman                TEXT NOT NULL,
    fiyat_tarihi         TEXT NOT NULL,
    kalite_sinifi_kodu   TEXT NOT NULL REFERENCES kalite_sinifi (kod),
    net_gram             INTEGER NOT NULL,
    birim_fiyat_kurus_kg INTEGER NOT NULL,
    tutar_kurus          INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS avans (
    id             INTEGER PRIMARY KEY,
    uretici_id     INTEGER NOT NULL REFERENCES uretici (id),
    verilis_tarihi TEXT NOT NULL,
    tutar_kurus    INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS kesinti_parametresi (
    id         INTEGER PRIMARY KEY,
    tur        TEXT NOT NULL,
    oran_baz_puan INTEGER NOT NULL,
    baslangic  TEXT NOT NULL,
    bitis      TEXT
);

CREATE TABLE IF NOT EXISTS odeme (
    id                INTEGER PRIMARY KEY,
    uretici_id        INTEGER NOT NULL REFERENCES uretici (id),
    odeme_tarihi      TEXT NOT NULL,
    odeme_brutu_kurus INTEGER NOT NULL,
    net_odeme_kurus   INTEGER NOT NULL
);

-- Bir fiş yalnızca bir ödemeye girer: fis_id UNIQUE.
CREATE TABLE IF NOT EXISTS odeme_fisi (
    odeme_id INTEGER NOT NULL REFERENCES odeme (id),
    sira     INTEGER NOT NULL,
    fis_id   INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),
    PRIMARY KEY (odeme_id, sira)
);

CREATE TABLE IF NOT EXISTS odeme_kesintisi (
    odeme_id      INTEGER NOT NULL REFERENCES odeme (id),
    sira          INTEGER NOT NULL,
    tur           TEXT NOT NULL,
    oran_baz_puan INTEGER NOT NULL,
    tutar_kurus   INTEGER NOT NULL,
    PRIMARY KEY (odeme_id, sira)
);

CREATE TABLE IF NOT EXISTS odeme_avans_mahsubu (
    odeme_id    INTEGER NOT NULL REFERENCES odeme (id),
    sira        INTEGER NOT NULL,
    avans_id    INTEGER NOT NULL REFERENCES avans (id),
    tutar_kurus INTEGER NOT NULL,
    PRIMARY KEY (odeme_id, sira)
);

-- Fiş başına bir depo girişi (K40): fis_id UNIQUE.
CREATE TABLE IF NOT EXISTS depo_girisi (
    id                 INTEGER PRIMARY KEY,
    tarih              TEXT NOT NULL,
    fis_id             INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),
    kalite_sinifi_kodu TEXT NOT NULL REFERENCES kalite_sinifi (kod),
    miktar_gram        INTEGER NOT NULL
);

-- Sisteme giriş yapan kişiler (S22, K54). Parola düz metin değil, tuzlu özet
-- (ParolaOzeti.metin). Kullanıcı adı küçük harfle saklanır; rol, Rol enum adı.
CREATE TABLE IF NOT EXISTS kullanici (
    kullanici_adi TEXT PRIMARY KEY,
    ad_soyad      TEXT NOT NULL,
    rol           TEXT NOT NULL,
    parola_ozeti  TEXT NOT NULL,
    aktif         INTEGER NOT NULL DEFAULT 1   -- 1 aktif, 0 pasif (K55; silme yok)
);

-- İşlem Günlüğü (K55): kayıt yapan her işlemin özeti, kalıcı. Yalnızca eklenir;
-- güncelleme ve silme yok. Alanlar ve kurallar sıralı alt tablolarda.
CREATE TABLE IF NOT EXISTS islem_kaydi (
    id        INTEGER PRIMARY KEY,
    zaman     TEXT NOT NULL,
    model     TEXT NOT NULL,
    islem     TEXT NOT NULL,
    kayit_id  INTEGER NOT NULL,
    yapan     TEXT               -- kullanıcı adı; oturumsuz istekte NULL
);
CREATE INDEX IF NOT EXISTS islem_kaydi_yapan ON islem_kaydi (yapan);

CREATE TABLE IF NOT EXISTS islem_kaydi_alani (
    islem_id  INTEGER NOT NULL REFERENCES islem_kaydi (id),
    sira      INTEGER NOT NULL,
    alan      TEXT NOT NULL,
    deger     TEXT NOT NULL,
    PRIMARY KEY (islem_id, sira)
);

CREATE TABLE IF NOT EXISTS islem_kaydi_kurali (
    islem_id  INTEGER NOT NULL REFERENCES islem_kaydi (id),
    sira      INTEGER NOT NULL,
    kural     TEXT NOT NULL,
    PRIMARY KEY (islem_id, sira)
);
