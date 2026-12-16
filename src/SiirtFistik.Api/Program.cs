// API'nin giriş noktası. K9 gereği burada hesap veya iş kararı bulunmaz:
// yalnızca servis kayıtları ve uç nokta eşlemeleri yer alır.

var builder = WebApplication.CreateBuilder(args);

// OpenAPI: uç noktaların makine tarafından okunabilir tanımını üretir
// (geliştirme ortamında /openapi/v1.json). Sözleşme geldiğinde (K3) bizim
// ürettiğimiz tanımı onunla karşılaştırmak için kullanılacak.
builder.Services.AddOpenApi();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
}

app.Run();
