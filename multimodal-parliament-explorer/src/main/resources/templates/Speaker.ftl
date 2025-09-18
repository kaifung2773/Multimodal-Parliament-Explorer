<#--Dieses Template stellt alle Abgeordneten dar, verteilt in die jeweiligen Parteien inklusive einer implementierten Suchfunktion.
 Erstellt von Ekin Ala.-->
<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <title>Alle Abgeordneten</title>
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>
<body>
<h1>Abgeordneten-Liste</h1>
<input type="text" id="speakerSearch" placeholder="Suche nach Abgeordneten">
<a style="margin-left: 15px" href="/">Tagesordnungspunkte</a>
<div>
    <#-- Liste mit allen Parteien -->
    <#assign partySet = []>
    <#list speakers as speaker>
        <#if speaker.party?? && !partySet?seq_contains(speaker.party)>
            <#assign partySet = partySet + [speaker.party]>
        </#if>
    </#list>

    <#-- Abgeordnete nach der jeweiligen Parteien -->
    <#list partySet as party>
        <h2>${party}</h2>
        <#list speakers?sort_by("lastname") as speaker> <#-- Alle Abgeordneten werden nach dem Nachnamen sortiert -->
            <#if speaker.party! == party>
                <div class="speaker">
                    <h3><a class="speaker-link" data-id="${speaker.getID()!''}">${speaker.firstName!''} ${speaker.lastname!''}</a></h3>
                </div>
            </#if>
        </#list>
    </#list>

    <!-- Abgeordnete ohne Partei -->
    <h2>Ohne Parteizugehörigkeit</h2>
    <#list speakers?sort_by("lastname") as speaker>  <#-- Alle Abgeordneten werden nach dem Nachnamen sortiert -->
        <#if !speaker.party?has_content>
            <div class="speaker">
                <h3><a class="speaker-link" data-id="${speaker.getID()!''}">${speaker.firstName!''} ${speaker.lastname!''}</a></h3>
            </div>
        </#if>
    </#list>
</div>

<script type="text/javascript">
    $(document).ready(function() {
        $('.speaker-link').each(function() {
            var speakerId = $(this).data('id');
            $(this).attr('href', 'http://localhost:7070/speaker/' + speakerId);
        });
    });

    $("#speakerSearch").on("keyup", function() {
        var value = $(this).val().toLowerCase();
        $(".speaker").filter(function() {
            $(this).toggle($(this).text().toLowerCase().indexOf(value) > -1)
        });
    });

</script>

</body>
</html>