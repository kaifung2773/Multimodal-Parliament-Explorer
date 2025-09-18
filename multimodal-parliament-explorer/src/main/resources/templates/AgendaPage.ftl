<#ftl output_format="HTML" auto_esc=true>
<#--Dieses Template zeigt alle Reden, die an dem jeweiligen Tagesordnungspunkte gehalten wurden. Inklusive des Sprechers.
 Erstellt von Ekin Ala und Chingis Shamuratov-->
<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${agendaTitle!} - Reden</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap/5.3.0/css/bootstrap.min.css">
    <style>
        .speech-card {
            margin-bottom: 30px;
            border-left: 5px solid blue;
        }
        .speech-meta {
            color: black;
            font-size: 0.9rem;
        }
        .sentiment-info-icon {
            font-size: 1.2em;
            color: #007bff;           /* A visible blue color */
            background-color: #f8f9fa; /* Light background */
            border-radius: 50%;       /* Make it circular */
            padding: 0.2em 0.4em;      /* Give it some padding */
            display: inline-block;    /* Ensure proper sizing */
            border: 1px solid #007bff;/* Optional: add a border */
            transition: background-color 0.2s, color 0.2s;
        }

        .sentiment-info-icon:hover {
            background-color: #007bff; /* Invert colors on hover */
            color: #fff;
        }
        }
    </style>
</head>
<body>
<a href="/">Zurück zu den Tagesordnungspunkten</a>
<div class="container mt-5">
    <h1 class="mb-2">${agendaIndex!}</h1>
    <h2 class="mb-4">${agendaTitle!}</h2>

    <div class="speeches-container">
        <#list speeches as speech>
            <div>
                <div>
                    <#if speakers[speech.speaker]??>
                        <h4 class="card-title">${speakers[speech.speaker].firstName!} ${speakers[speech.speaker].lastname!}</h4>
                        <p class="speech-meta">
                            ${speakers[speech.speaker].party!} -
                            <a href="/speaker/${speech.speaker}">Profil ansehen</a>
                        </p>
                        <#if speakerImages[speech.speaker]??>
                            <div>
                                <img src="${speakerImages[speech.speaker].imageURL!}">
                            </div>
                        <#else>
                            <div>
                                <p><em>Kein Bild verfügbar</em></p>
                            </div>
                        </#if>
                    <#else>
                        <h4 class="card-title">Redner ID: ${speech.speaker}</h4>
                    </#if>
                </div>
                <small class="text-muted">
                    ${(speech.date?string("dd.MM.yyyy"))!}
                </small>
            </div>

            <div class="speech-card">
                <div class="card-body">
                    <h3>Rede vom ${speech.date?string("dd.MM.yyyy")} - ID: ${speech.ID}</h3>

                    <#assign showVideo = false>
                    <#assign videoFileName = "">
                    <#list videoData as video>
                        <#if video._id == speech.ID>
                            <#assign showVideo = true>
                            <#assign videoFileName = video.fileName>
                            <#break>
                        </#if>
                    </#list>
                    <#if showVideo>
                        <video id="myVideo_${speech.ID}" controls width="600">
                            <source src="./videos/${videoFileName}" type="video/mp4">
                            Your browser does not support the video tag.
                        </video>
                    </#if>

                    <!-- Buttons to switch between views -->
                    <div class="view-switcher">
                        <button class="view-btn" onclick="switchView('${speech.ID}', 'vader')">Vader Sentiment</button>
                        <button class="view-btn" onclick="switchView('${speech.ID}', 'pos')">POS Colored</button>
                        <button class="view-btn" onclick="switchView('${speech.ID}', 'entity')">Named Entities Colored</button>
                    </div>

                    <!-- Container for the speech text views -->
                    <div id="speechText_${speech.ID}" class="speech-text">
                        <!-- Vader Sentiment view (default) -->
                        <div class="view view-vader" style="display:block;">
                            ${coloredSpeeches[speech.ID].vaderSentiment?no_esc}
                        </div>

                        <!-- POS colored view with legend -->
                        <div class="view view-pos" style="display:none;">
                            ${coloredSpeeches[speech.ID].pos?no_esc}
                            <div class="legend">
                                <strong>Legende (POS):</strong>
                                <br>
                                <#list coloredSpeeches[speech.ID].posesLegend as item>
                                    <span style="color:${item.color}; margin-right: 10px;">${item.type}</span>
                                </#list>
                            </div>
                        </div>

                        <!-- Named Entities colored view with legend -->
                        <div class="view view-entity" style="display:none;">
                            ${coloredSpeeches[speech.ID].entity?no_esc}
                            <div class="legend">
                                <strong>Legende (Named Entities):</strong>
                                <br>
                                <#list coloredSpeeches[speech.ID].namedEntitiesLegend as item>
                                    <span style="color:${item.color}; margin-right: 10px;">${item.type}</span>
                                </#list>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <script>
                function switchView(speechId, mode) {
                    var container = document.getElementById("speechText_" + speechId);
                    var views = container.getElementsByClassName("view");
                    for (var i = 0; i < views.length; i++) {
                        views[i].style.display = "none";
                    }
                    var target = container.getElementsByClassName("view-" + mode)[0];
                    if (target) {
                        target.style.display = "block";
                    }
                }
            </script>
        </#list>
    </div>
</div>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        document.querySelectorAll(".sentiment-info-icon").forEach(function(icon) {
            icon.addEventListener("click", function() {
                // Read data attributes
                const sentiment = icon.getAttribute("data-sentiment");
                const subjectivity = icon.getAttribute("data-subjectivity");
                const pos = icon.getAttribute("data-pos");
                const neu = icon.getAttribute("data-neu");
                const neg = icon.getAttribute("data-neg");
                alert("Sentiment: " + sentiment +
                    "\nSubjectivity: " + subjectivity +
                    "\nPositive: " + pos +
                    "\nNeutral: " + neu +
                    "\nNegative: " + neg);
            });
        });
    });
</script>
</body>
</html>