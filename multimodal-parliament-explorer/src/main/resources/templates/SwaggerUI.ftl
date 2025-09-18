<#--Dieses Template stellt die Swagger UI für die REST API-Dokumentation dar, bzw verweist darauf.
 Erstellt von Ekin Ala.-->
<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>API Dokumentation</title>
    <link rel="stylesheet" type="text/css" href="https://cdnjs.cloudflare.com/ajax/libs/swagger-ui/5.12.0/swagger-ui.min.css" />
    <style>
        html {
            box-sizing: border-box;
            overflow-y: scroll;
        }

        *,
        *:before,
        *:after {
            box-sizing: inherit;
        }

        body {
            margin: 0;
            background: #fafafa;
        }

        .topbar {
            padding: 10px 30px;
            background-color: #f8f9fa;
        }

        .topbar a {
            margin-right: 20px;
            text-decoration: none;
            color: #0d6efd;
        }
    </style>
</head>
<body>
<div class="topbar">
    <a href="/">Zur Tagesordnungspunkte</a>
    <a href="/speaker">Zur Abgeordneten Liste</a>
    <a href="/nlp">Zur NLP-Analyse</a>
</div>

<div id="swagger-ui"></div>

<script src="https://cdnjs.cloudflare.com/ajax/libs/swagger-ui/5.12.0/swagger-ui-bundle.min.js"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/swagger-ui/5.12.0/swagger-ui-standalone-preset.min.js"></script>
<script>
    window.onload = function() {
        // Konfiguriere Swagger UI
        const ui = SwaggerUIBundle({
            url: "/public/api-docs/openapi.yaml",
            dom_id: '#swagger-ui',
            deepLinking: true,
            presets: [
                SwaggerUIBundle.presets.apis,
                SwaggerUIStandalonePreset
            ],
            plugins: [
                SwaggerUIBundle.plugins.DownloadUrl
            ],
            layout: "StandaloneLayout"
        });
        window.ui = ui;
    };
</script>
</body>
</html>