<#--Dieses Template stellt alle Tagesordnungspunkte der Wahlperiode dar.
 Erstellt von Ekin Ala.-->
<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tagesordnungspunkte</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap/5.3.0/css/bootstrap.min.css">
    <style>
        .agenda-card {
            margin-bottom: 20px;
            transition: transform 0.3s;
        }
    </style>
</head>
<body>
<a style="margin-left: 20px" href="/speaker">Zur Abgeordneten Liste</a>
<a style="margin-left: 20px" href="/nlp">Zur NLP-Analyse</a>
<div class="container mt-5">
    <h1 class="mb-4">Tagesordnungspunkte</h1>

    <div class="row">
        <#list agendaItems as agenda>
            <div class="col-md-6 col-lg-4">
                <div class="card agenda-card">
                    <div class="card-body">
                        <h5 class="card-title">${agenda.title!}</h5>
                        <a href="/agenda/${agenda.encodedId!}" class="btn btn-primary">Reden anzeigen</a>
                    </div>
                </div>
            </div>
        </#list>
    </div>
</div>
</body>
</html>