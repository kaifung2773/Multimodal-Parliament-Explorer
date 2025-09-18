<#--Dieses Template stellt die Meta-Daten eines jeden Abgeordneten dar, inklusive aller gehaltenen Reden.
 Erstellt von Ekin Ala.-->
<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <title>Abgeordneten-Details</title>
</head>
<body>
<a href="/speaker">Zur Abgeordneten Liste</a>
<a style="margin-left: 20px" href="/">Zurück zu den Tagesordnungspunkten</a>
<div>
    <div>
        <h1>${speaker.title} ${speaker.firstName} ${speaker.lastname}</h1>
        <div>
            <div>
                <h2>Persönliche Informationen</h2>
                <p><strong>Partei:</strong> ${speaker.party}</p>
                <p><strong>Geburtsdatum:</strong> ${speaker.birthdate?date}</p>
                <p><strong>Geschlecht:</strong> ${speaker.gender}</p>
                <p><strong>Familienstand:</strong> ${speaker.maritalStatus}</p>
                <p><strong>Geburtsort:</strong> ${speaker.birthplace}</p>
                <p><strong>Religion:</strong> ${speaker.religion}</p>
                <p><strong>Beruf:</strong> ${speaker.occupation}</p>
                <#if speakerImage?? && speakerImage.imageURL?has_content>
                    <div>
                        <img src="${speakerImage.imageURL}">
                    </div>
                <#else>
                    <div>
                        <p><em>Kein Bild verfügbar</em></p>
                    </div>
                </#if>
                <p><strong>Vita:</strong> ${speaker.vita}</p>
                <hr>
            </div>
            <div class="speeches-list">
                <#if speeches?? && speeches?size gt 0>
                    <#list speeches as speech>
                        <div class="speech">
                            <h3>Rede vom ${speech.date?date}</h3>
                            <#-- Check if there's a matching video in videoData -->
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
                                    <source src="/videos/${videoFileName}" type="video/mp4">
                                    Your browser does not support the video tag.
                                </video>
                            </#if>
                            <p><strong>Tagesordnungspunkt:</strong> ${speech.agendaTitle}</p>
                            <div class="speech-content">
                                <#list speech.content as content>
                                    <#if content.type == "text">
                                        <p>${content.text}</p>
                                    <#elseif content.type == "comment">
                                        <p><em>${content.text}</em></p>
                                    </#if>
                                </#list>
                            </div>
                        </div>
                        <hr>
                    </#list>
                <#else>
                    <p>Dieser Abgeordnete hat keine Rede gehalten.</p>
                </#if>
            </div>
        </div>
    </div>
</div>

</body>
</html>