<#--Dieses Template zeigt die NLP Analysen der Reden, dargestellt in verschiedenen Diagrammen.
Bubble chart orientiert an: https://observablehq.com/@d3/bubble-chart-component
Bar chart orientiert an: https://observablehq.com/@d3/bar-chart/2
Radar chart orientiert an: https://observablehq.com/@observablehq/plot-radar-chart
Sunburst chart orientiert an: https://observablehq.com/@d3/sunburst/2
Erstellt von Ekin Ala.-->
<!DOCTYPE html>
<html lang="de">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>NLP-Analyse - Topics</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/d3@7"></script>

    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Helvetica, Arial, sans-serif;
            margin: 0;
            padding: 20px;
            background-color: #f5f5f5;
            color: #333;
        }

        h1 {
            color: #1b1b1b;
            margin-bottom: 30px;
            font-weight: 600;
            font-size: 28px;
        }

        .chart-container {
            margin: 20px auto;
            padding: 20px;
            border-radius: 8px;
            background-color: white;
            box-shadow: 0 1px 3px rgba(0,0,0,0.12), 0 1px 2px rgba(0,0,0,0.24);
            max-width: 1000px;
        }

        .chart-title {
            margin-bottom: 15px;
            font-size: 20px;
            font-weight: 500;
            color: #333;
        }

        .chart-description {
            margin-bottom: 20px;
            color: #666;
            font-size: 14px;
            line-height: 1.5;
        }

        #topics-bubble-chart {
            width: 100%;
            height: 600px;
            overflow: hidden;
        }

        #pos-bar-chart {
            width: 100%;
            height: 400px;
            overflow: hidden;
        }

        #entities-sunburst-chart {
            width: 100%;
            height: 500px;
            overflow: hidden;
        }

        .tooltip {
            position: absolute;
            pointer-events: none;
            background: rgba(255, 255, 255, 0.95);
            color: #333;
            border-radius: 4px;
            font-size: 12px;
            padding: 10px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.2);
            z-index: 1000;
            max-width: 220px;
            line-height: 1.4;
            border-left: 4px solid #3182bd;
        }

        .tooltip strong {
            display: block;
            font-size: 14px;
            margin-bottom: 5px;
        }

        .bubble {
            transition: opacity 200ms ease;
        }

        .bubble:hover {
            opacity: 0.9;
        }

        .bubble-label {
            font-family: sans-serif;
            pointer-events: none;
            text-anchor: middle;
            dominant-baseline: middle;
            fill-opacity: 0.7;
            font-weight: 500;
        }

        .bar:hover {
            opacity: 0.8;
        }

        svg {
            border-radius: 4px;
            background-color: #f9f9f9;
            border: 1px solid #eaeaea;
        }

        .axis-label {
            font-size: 14px;
        }
    </style>
</head>
<body>
<a style="margin-left: 20px" href="/">Zurück zu den Tagesordnungspunkten</a>
<h1>NLP-Analyse</h1>

<div style="margin: 20px auto; max-width: 1000px; padding: 15px; background-color: white; border: 1px solid #ddd;">
    <h3>Dokumente filtern</h3>

    <div style="margin-bottom: 10px;">
        <select id="ids-select" style="width: 300px; padding: 8px;" multiple>
            <option value="">IDs werden geladen...</option>
        </select>
        <span style="margin-left: 10px; font-size: 12px; color: #666;">
        Mehrfachauswahl: Strg/Cmd für einzelne IDs, Shift für Bereiche
    </span>
    </div>

    <div style="margin-bottom: 10px;">
        <button id="apply-filter" style="padding: 8px 15px; background-color: #4682b4; color: white; border: none; cursor: pointer; margin-right: 10px;">Filter anwenden</button>
        <button id="reset-filter" style="padding: 8px 15px; background-color: #999; color: white; border: none; cursor: pointer;">Zurücksetzen</button>
        <button id="export-pdf" style="padding: 8px 15px; background-color: #d9534f; color: white; border: none; cursor: pointer;"><i class="fas fa-file-pdf"></i> Als PDF exportieren</button>
    </div>

    <div id="selected-ids" style="margin-top: 10px; font-size: 12px;"></div>
</div>

<div class="chart-container">
    <div class="chart-title">Topics der Reden</div>
    <div class="chart-description">
        Diese Visualisierung zeigt die im Text erkannten Themen als Bubble Chart. Die Größe der Bubbles repräsentiert die relative Häufigkeit des Themas,
        während die Farbintensität die durchschnittliche Relevanz darstellt. Hovern über eine Bubble für Details.
    </div>
    <div id="topics-bubble-chart"></div>
</div>

<div class="chart-container">
    <div class="chart-title">POS Typen</div>
    <div class="chart-description">
        Dieser Balkendiagramm zeigt die Verteilung der verschiedenen Wortarten im analysierten Text. Die Höhe jedes Balkens
        repräsentiert die Häufigkeit des Vorkommens. Hovern über einen Balken für genaue Werte.
    </div>
    <div id="pos-bar-chart"></div>
</div>

<div class="chart-container">
    <div class="chart-title">Sentiment Analyse</div>
    <div class="chart-description">
        Dieses Radar-Diagramm zeigt die durchschnittliche Sentiment-Verteilung in den analysierten Reden.
        Positive, neutrale und negative Stimmungen werden neben dem Gesamtsentiment angezeigt.
    </div>
    <div id="sentiment-radar-chart"></div>
</div>

<div class="chart-container">
    <div class="chart-title">Named Entities Verteilung</div>
    <div class="chart-description">
        Diese Sunburst-Visualisierung zeigt die Verteilung von erkannten Named Entities aus den Reden.
        Jeder Kreissektor repräsentiert einen Entity-Typ wie Person (PER), Ort (LOC), Organisation (ORG) etc.
        Die Größe des Sektors entspricht der Häufigkeit des Vorkommens.
    </div>
    <div id="entities-sunburst-chart"></div>
</div>

<script>

    let originalBubbleData = {
        children: [
            <#list topicBubbleData.children as bubble>
            {
                id: "${bubble.id?js_string}",
                value: ${bubble.value?c},
                score: ${bubble.score?c}
            }<#if bubble_has_next>,</#if>
            </#list>
        ]
    };

    let originalPosData = [
        <#list posBarData as bar>
        {
            category: "${bar.category?js_string}",
            value: ${bar.value?c}
        }<#if bar_has_next>,</#if>
        </#list>
    ];

    let originalRadarData = [
        <#list sentimentRadarData as point>
        {
            category: "${point.category?js_string}",
            value: ${point.value?c}
        }<#if point_has_next>,</#if>
        </#list>
    ];

    // Named Entities Daten
    let originalEntitiesSunburstData = JSON.parse('${namedEntitiesData}');

    // Aktuelle Daten
    let bubbleData = JSON.parse(JSON.stringify(originalBubbleData));
    let posData = JSON.parse(JSON.stringify(originalPosData));
    let radarData = JSON.parse(JSON.stringify(originalRadarData));
    let entitiesSunburstData = JSON.parse(JSON.stringify(originalEntitiesSunburstData));

    // Ausgewählte IDs
    let selectedIds = [];

    document.addEventListener('DOMContentLoaded', function() {
        createBubbleChart();
        createBarChart();
        createRadarChart();
        createSunburstChart();

        // IDs laden
        $.ajax({
            url: '/nlp/ids',
            type: 'GET',
            success: function(response) {
                if (response.ids && response.ids.length > 0) {
                    const select = $('#ids-select');
                    select.empty();

                    response.ids.forEach(function(id) {
                        select.append($('<option>', {
                            value: id,
                            text: id
                        }));
                    });

                    // Multiple select mit einfacher Funktionalität
                    select.on('change', function() {
                        updateSelectedIds();
                    });
                }
            },
            error: function(error) {
                console.error('Fehler beim Laden der IDs:', error);
                $('#ids-select').html('<option>Fehler beim Laden der IDs</option>');
            }
        });

        // Aktualisiere ausgewählte IDs
        function updateSelectedIds() {
            selectedIds = $('#ids-select').val() || [];

            const container = $('#selected-ids');
            if (selectedIds.length === 0) {
                container.text('Keine IDs ausgewählt. Alle Daten werden angezeigt.');
            } else {
                container.text('Ausgewählte IDs: ' + selectedIds.join(', '));
            }
        }

        // Filter anwenden
        $('#apply-filter').on('click', function() {
            if (selectedIds.length === 0) {
                // Originaldaten wiederherstellen
                bubbleData = JSON.parse(JSON.stringify(originalBubbleData));
                posData = JSON.parse(JSON.stringify(originalPosData));
                radarData = JSON.parse(JSON.stringify(originalRadarData));
                entitiesSunburstData = JSON.parse(JSON.stringify(originalEntitiesSunburstData));

                // Charts aktualisieren
                updateAllCharts();
                return;
            }

            // Daten filtern
            $.ajax({
                url: '/nlp/filter',
                type: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({ ids: selectedIds }),
                success: function(response) {
                    // Daten aktualisieren
                    bubbleData = response.topicBubbleData || bubbleData;
                    posData = response.posBarData || posData;
                    radarData = response.sentimentRadarData || radarData;
                    entitiesSunburstData = response.namedEntitiesData || entitiesSunburstData;

                    updateAllCharts();
                },
                error: function(error) {
                    console.error('Fehler beim Filtern der Daten:', error);
                    alert('Fehler beim Filtern der Daten.');
                }
            });
        });

        // Filter zurücksetzen
        $('#reset-filter').on('click', function() {
            $('#ids-select').val([]);
            selectedIds = [];
            updateSelectedIds();

            // Originaldaten wiederherstellen
            bubbleData = JSON.parse(JSON.stringify(originalBubbleData));
            posData = JSON.parse(JSON.stringify(originalPosData));
            radarData = JSON.parse(JSON.stringify(originalRadarData));
            entitiesSunburstData = JSON.parse(JSON.stringify(originalEntitiesSunburstData));

            updateAllCharts();
        });

        function updateAllCharts() {
            // Vorhandene Charts entfernen
            d3.select('#topics-bubble-chart').selectAll('svg').remove();
            d3.select('#pos-bar-chart').selectAll('svg').remove();
            d3.select('#sentiment-radar-chart').selectAll('svg').remove();
            d3.select('#entities-sunburst-chart').selectAll('svg').remove();

            // Charts neu erstellen
            createBubbleChart();
            createBarChart();
            createRadarChart();
            createSunburstChart();
        }
    });

    // Funktion für den Bubble Chart
    function createBubbleChart() {
        console.log("Originale Bubble-Daten:", JSON.stringify(bubbleData, null, 2));
        const container = document.getElementById('topics-bubble-chart');
        const width = container.clientWidth;
        const height = container.clientHeight;

        // Tooltip
        const tooltip = d3.select('body').append('div')
            .attr('class', 'tooltip')
            .style('opacity', 0);

        // SVG
        const svg = d3.select('#topics-bubble-chart')
            .append('svg')
            .attr('width', width)
            .attr('height', height)
            .attr('viewBox', [0, 0, width, height])
            .attr('style', 'max-width: 100%; height: auto;');


        const root = d3.hierarchy(bubbleData)
            .sum(d => d.value)
            .sort((a, b) => b.value - a.value);

        // Pack-Layout anwenden
        const pack = d3.pack()
            .size([width, height])
            .padding(3);

        pack(root);

        // Farbskala blau
        const colorScale = d3.scaleSequential()
            .domain([0, 1])
            .interpolator(d3.interpolate("#c6dbef", "#1f77b4"));

        // Bubbles als DOM-Nodes anlegen
        const node = svg.append("g")
            .selectAll("g")
            .data(root.children || [])
            .join("g")
            .attr("transform", function(d) {
                return "translate(" + d.x + "," + d.y + ")";
            });

        // Kreise hinzufügen
        node.append("circle")
            .attr("r", d => d.r)
            .attr("fill", d => colorScale(d.data.score))
            .attr("fill-opacity", 0.8)
            .attr("stroke", d => d3.rgb(colorScale(d.data.score)).darker(0.5))
            .attr("stroke-width", 1)
            .on("mouseover", function(event, d) {
                d3.select(this)
                    .attr("stroke-width", 2)
                    .attr("fill-opacity", 1);

                tooltip.transition()
                    .duration(200)
                    .style("opacity", 1);

                const html = "<strong>" + d.data.id + "</strong>" +
                    "<hr style='margin: 4px 0; opacity: 0.3'>" +
                    "<span>Häufigkeit: " + d.data.value + "</span><br>" +
                    "<span>Relevanz-Score: " + d.data.score.toFixed(3) + "</span>";

                tooltip.html(html)
                    .style("left", (event.pageX + 10) + "px")
                    .style("top", (event.pageY - 28) + "px");
            })
            .on("mouseout", function() {
                d3.select(this)
                    .attr("stroke-width", 1)
                    .attr("fill-opacity", 0.8);

                tooltip.transition()
                    .duration(500)
                    .style("opacity", 0);
            });

        // Text hinzufügen, wenn die Blase groß genug ist
        node.filter(d => d.r > 20)
            .append("text")
            .attr("text-anchor", "middle")
            .attr("dy", "0.35em")
            .attr("font-size", d => Math.min(d.r / 4, 14))
            .style("fill", d => d.data.score > 0.5 ? "white" : "#333")
            .style("font-weight", 500)
            .style("pointer-events", "none")
            .text(d => d.data.id);
    }

    // Funktion für das Bar Chart
    function createBarChart() {
        const barContainer = document.getElementById('pos-bar-chart');
        const barWidth = barContainer.clientWidth;
        const barHeight = barContainer.clientHeight;

        const marginTop = 30;
        const marginRight = 30;
        const marginBottom = 80;
        const marginLeft = 60;
        const innerBarWidth = barWidth - marginLeft - marginRight;
        const innerBarHeight = barHeight - marginTop - marginBottom;

        // Tooltip
        const barTooltip = d3.select('body').append('div')
            .attr('class', 'tooltip')
            .style('opacity', 0);

        // SVG
        const barSvg = d3.select('#pos-bar-chart')
            .append('svg')
            .attr('width', barWidth)
            .attr('height', barHeight)
            .attr('viewBox', [0, 0, barWidth, barHeight])
            .attr('style', 'max-width: 100%; height: auto;');

        // SVG-Gruppe mit Margins
        const barGroup = barSvg.append("g")
            .attr("transform", "translate(" + marginLeft + "," + marginTop + ")");

        // X-Skala für Kategorien
        const x = d3.scaleBand()
            .domain(posData.map(d => d.category))
            .range([0, innerBarWidth])
            .padding(0.2);

        // Y-Skala für Werte
        const y = d3.scaleLinear()
            .domain([0, d3.max(posData, d => d.value) * 1.1]) // 10% Platz oben lassen
            .nice()
            .range([innerBarHeight, 0]);

        // X-Achse
        barGroup.append("g")
            .attr("transform", "translate(0," + innerBarHeight + ")")
            .call(d3.axisBottom(x))
            .selectAll("text")
            .attr("transform", "translate(-10,0)rotate(-45)")
            .style("text-anchor", "end")
            .style("font-size", "12px");

        // Y-Achse
        barGroup.append("g")
            .call(d3.axisLeft(y))
            .selectAll("text")
            .style("font-size", "12px");

        // Balken
        barGroup.selectAll(".bar")
            .data(posData)
            .join("rect")
            .attr("class", "bar")
            .attr("x", d => x(d.category))
            .attr("y", d => y(d.value))
            .attr("width", x.bandwidth())
            .attr("height", d => innerBarHeight - y(d.value))
            .attr("fill", "#4682b4")
            .attr("stroke", "#2c5e8e")
            .attr("stroke-width", 1)
            .on("mouseover", function(event, d) {
                d3.select(this)
                    .attr("fill", "#5c96c9")
                    .attr("stroke-width", 2);

                barTooltip.transition()
                    .duration(200)
                    .style("opacity", 1);

                let tooltip_content = "";

                switch(d.category) {
                    case "NOUN": tooltip_content = "Substantive"; break;
                    case "VERB": tooltip_content = "Verben"; break;
                    case "ADJ": tooltip_content = "Adjektive"; break;
                    case "ADV": tooltip_content = "Adverbien"; break;
                    case "ADP": tooltip_content = "Adpositionen (z.B. Präpositionen)"; break;
                    case "DET": tooltip_content = "Determinanten (z.B. Artikel)"; break;
                    case "PRON": tooltip_content = "Pronomen"; break;
                    case "CCONJ": tooltip_content = "Konjunktionen"; break;
                    case "SCONJ": tooltip_content = "Subordinierende Konjunktionen"; break;
                    case "NUM": tooltip_content = "Zahlen"; break;
                    case "PART": tooltip_content = "Partikeln"; break;
                    case "INTJ": tooltip_content = "Interjektionen"; break;
                    case "PROPN": tooltip_content = "Eigennamen"; break;
                    case "PUNCT": tooltip_content = "Zeichensetzung"; break;
                    default: tooltip_content = d.category;
                }

                const html = "<strong>" + tooltip_content + "</strong>" +
                    "<hr style='margin: 4px 0; opacity: 0.3'>" +
                    "<span>Anzahl: " + d.value.toLocaleString() + "</span>";

                barTooltip.html(html)
                    .style("left", (event.pageX + 10) + "px")
                    .style("top", (event.pageY - 28) + "px");
            })
            .on("mouseout", function() {
                d3.select(this)
                    .attr("fill", "#4682b4")
                    .attr("stroke-width", 1);

                barTooltip.transition()
                    .duration(500)
                    .style("opacity", 0);
            });

        // X-Achsenbeschriftung
        barGroup.append("text")
            .attr("class", "axis-label")
            .attr("text-anchor", "middle")
            .attr("x", innerBarWidth / 2)
            .attr("y", innerBarHeight + 60)
            .text("Wortart");

        // Y-Achsenbeschriftung
        barGroup.append("text")
            .attr("class", "axis-label")
            .attr("text-anchor", "middle")
            .attr("transform", "rotate(-90)")
            .attr("y", -40)
            .attr("x", -innerBarHeight / 2)
    }


    // Funktion für das Radar Chart
    function createRadarChart() {
        const radarContainer = document.getElementById('sentiment-radar-chart');
        const width = radarContainer.clientWidth;
        const height = 500;

        // Daten für das Radar-Chart
        const radarData = [
            <#list sentimentRadarData as point>
            {
                category: "${point.category?js_string}",
                value: ${point.value?c}
            }<#if point_has_next>,</#if>
            </#list>
        ];

        console.log("Radar data:", radarData);

        // SVG
        const radarSvg = d3.select('#sentiment-radar-chart')
            .append('svg')
            .attr('width', width)
            .attr('height', height)
            .attr('viewBox', [0, 0, width, height])
            .attr('style', 'max-width: 100%; height: auto;');

        // Radar-Chart Konfiguration
        const margin = {top: 50, right: 80, bottom: 50, left: 80};
        const innerWidth = width - margin.left - margin.right;
        const innerHeight = height - margin.top - margin.bottom;
        const radius = Math.min(innerWidth, innerHeight) / 2;
        const centerX = width / 2;
        const centerY = height / 2;

        // Radar-Gruppe
        const radarGroup = radarSvg.append('g')
            .attr('transform', 'translate(' + centerX + ', ' + centerY + ')');

        // Kategorien aus den Daten extrahieren
        const categories = radarData.map(d => d.category);
        console.log("Categories:", categories);

        // Winkel manuell berechnen, um sicherzustellen, dass jede Kategorie eine eigene Position hat
        const angleStep = (2 * Math.PI) / categories.length;
        const angles = {};
        categories.forEach((cat, i) => {
            angles[cat] = i * angleStep;
        });

        // Skala für Radius
        const maxValue = d3.max(radarData, d => d.value);
        const radiusScale = d3.scaleLinear()
            .domain([0, Math.max(maxValue * 1.1, 1.0)]) // Obergrenze leicht erhöhen
            .range([0, radius]);

        // Hintergrund-Kreise zeichnen
        const ticks = 5;
        radarGroup.selectAll('.radar-circle')
            .data(d3.range(1, ticks + 1).map(i => i / ticks))
            .join('circle')
            .attr('class', 'radar-circle')
            .attr('r', d => radiusScale(d * radiusScale.domain()[1]))
            .attr('fill', 'none')
            .attr('stroke', '#ddd')
            .attr('stroke-width', 1);

        // Wertebeschriftungen für die Hintergrund-Kreise
        radarGroup.selectAll('.radar-tick-label')
            .data(d3.range(1, ticks + 1).map(i => i / ticks * radiusScale.domain()[1]))
            .join('text')
            .attr('class', 'radar-tick-label')
            .attr('x', 5)  // leicht nach rechts versetzt von der y-Achse
            .attr('y', d => -radiusScale(d))
            .attr('text-anchor', 'start')
            .attr('font-size', '10px')
            .attr('fill', '#999')
            .text(d => d.toFixed(2));

        // Achsenlinien zeichnen
        radarGroup.selectAll('.radar-axis')
            .data(categories)
            .join('line')
            .attr('class', 'radar-axis')
            .attr('x1', 0)
            .attr('y1', 0)
            .attr('x2', (d) => radius * Math.sin(angles[d]))
            .attr('y2', (d) => -radius * Math.cos(angles[d]))
            .attr('stroke', '#aaa')
            .attr('stroke-width', 1.5);

        // Achsenbeschriftungen
        radarGroup.selectAll('.radar-label')
            .data(categories)
            .join('text')
            .attr('class', 'radar-label')
            .attr('x', (d) => (radius + 20) * Math.sin(angles[d]))
            .attr('y', (d) => -(radius + 20) * Math.cos(angles[d]))
            .attr('text-anchor', (d) => {
                const angle = angles[d];
                if (Math.abs(Math.sin(angle)) < 0.1) {
                    return 'middle';
                }
                return Math.sin(angle) > 0 ? 'start' : 'end';
            })
            .attr('dominant-baseline', (d) => {
                const angle = angles[d];
                if (Math.abs(Math.cos(angle)) < 0.1) {
                    return 'middle';
                }
                return Math.cos(angle) > 0 ? 'baseline' : 'hanging';
            })
            .attr('font-size', '14px')
            .attr('fill', '#555')
            .text(d => d);

        // Punkte für die Radar-Fläche berechnen
        const radarPoints = [];
        categories.forEach(cat => {
            const dataPoint = radarData.find(d => d.category === cat);
            radarPoints.push({
                category: cat,
                value: dataPoint ? dataPoint.value : 0,
                angle: angles[cat]
            });
        });

        // Radar-Fläche zeichnen
        radarGroup.selectAll('.radar-line')
            .data([radarPoints])
            .join('path')
            .attr('class', 'radar-area')
            .attr('d', d => {
                return d3.lineRadial()
                    .angle(d => d.angle)
                    .radius(d => radiusScale(d.value))
                    .curve(d3.curveLinearClosed)(d);
            })
            .attr('fill', 'rgba(70, 130, 180, 0.5)')
            .attr('stroke', '#4682b4')
            .attr('stroke-width', 2);

        // Datenpunkte hinzufügen
        radarGroup.selectAll('.radar-point')
            .data(radarPoints)
            .join('circle')
            .attr('class', 'radar-point')
            .attr('cx', d => radiusScale(d.value) * Math.sin(d.angle))
            .attr('cy', d => -radiusScale(d.value) * Math.cos(d.angle))
            .attr('r', 5)
            .attr('fill', '#4682b4')
            .attr('stroke', '#fff')
            .attr('stroke-width', 1.5);
    }

    function createSunburstChart() {
        const sunburstContainer = document.getElementById('entities-sunburst-chart');
        const width = sunburstContainer.clientWidth || 800;
        const height = 500;

        // SVG erstellen
        const svg = d3.select('#entities-sunburst-chart')
            .append('svg')
            .attr('width', width)
            .attr('height', height)
            .attr('viewBox', [0, 0, width, height])
            .attr('style', 'max-width: 100%; height: auto;');

        const centerX = width ? width / 2 : 400;
        const centerY = height ? height / 2 : 250;

        const g = svg.append('g')
            .attr('transform', 'translate(' + centerX + ',' + centerY + ')');

        // Tooltip
        const tooltip = d3.select('body').append('div')
            .attr('class', 'tooltip')
            .style('opacity', 0);

        // Farbpalette für verschiedene Entity-Typen
        const color = d3.scaleOrdinal()
            .domain(["PER", "ORG", "LOC", "MISC", "OTHER"])
            .range(["#1f77b4", "#ff7f0e", "#2ca02c", "#d62728", "#9467bd"]);

        // Partition-Layout erstellen
        const partition = data => {
            const root = d3.hierarchy(data)
                .sum(d => d.value)
                .sort((a, b) => b.value - a.value);
            return d3.partition()
                .size([2 * Math.PI, root.height + 1])
                (root);
        };

        const root = partition(entitiesSunburstData);

        root.each(d => d.current = d);

        // Radiusskala setzen
        const radius = Math.min(width, height) / 6;

        // Arc-Generator für die Kreissegmente
        const arc = d3.arc()
            .startAngle(d => d.x0)
            .endAngle(d => d.x1)
            .padAngle(d => Math.min((d.x1 - d.x0) / 2, 0.005))
            .padRadius(radius * 1.5)
            .innerRadius(d => d.y0 * radius)
            .outerRadius(d => Math.max(d.y0 * radius, d.y1 * radius - 1));

        // Kreissegmente zeichnen
        const path = g.append("g")
            .selectAll("path")
            .data(root.descendants().slice(1))
            .join("path")
            .attr("fill", d => {
                // Farbe basierend auf der Entity-Kategorie zuweisen
                while (d.depth > 1) d = d.parent;
                return color(d.data.name);
            })
            .attr("fill-opacity", 0.8)
            .attr("d", d => arc(d.current))
            .style("cursor", "pointer");

        // Mouseover-Effekte für Tooltip
        path.on("mouseover", function(event, d) {
            d3.select(this)
                .attr("fill-opacity", 1);

            const entityTypeDescriptions = {
                "PER": "Person",
                "ORG": "Organisation",
                "LOC": "Ort/Geographische Entität",
                "MISC": "Verschiedenes/Sonstiges"
            };

            // Tooltip anzeigen
            tooltip.transition()
                .duration(200)
                .style("opacity", 1);

            const entityType = d.data.name;
            const entityCount = d.value;
            const entityTypeDescription = entityTypeDescriptions[entityType] || entityType;

            const html =
                "<strong>" + (entityTypeDescriptions[entityType] || entityType) + "</strong>" +
                "<hr style='margin: 4px 0; opacity: 0.3'>" +
                "<span>Anzahl: " + entityCount + "</span>";

            tooltip.html(html)
                .style("left", (event.pageX + 10) + "px")
                .style("top", (event.pageY - 28) + "px");
        })
            .on("mouseout", function() {
                d3.select(this)
                    .attr("fill-opacity", 0.8);

                tooltip.transition()
                    .duration(500)
                    .style("opacity", 0);
            });

        // Beschriftungen für die Kreissegmente
        const label = g.append("g")
            .attr("pointer-events", "none")
            .attr("text-anchor", "middle")
            .selectAll("text")
            .data(root.descendants().slice(1))
            .join("text")
            .attr("transform", d => {
                const x = (d.x0 + d.x1) / 2;
                const y = (d.y0 + d.y1) / 2 * radius;
                const rotate = x < Math.PI ? 0 : 180;
                const translate = 'translate(' + (y * Math.sin(x)) + ',' + (-y * Math.cos(x)) + ')';
                return translate + ' rotate(' + rotate + ')';
            })
            .attr("dy", "0.35em")
            .attr("font-size", d => {
                const angle = d.x1 - d.x0;
                const minSize = 8;
                const maxSize = 14;
                return Math.max(minSize, Math.min(maxSize, angle * radius * 2)) + "px";
            })
            .attr("fill", "white")
            .attr("opacity", d => {
                // Nur Text anzeigen, wenn das Segment groß genug ist
                const angle = d.x1 - d.x0;
                return angle > 0.2 ? 1 : 0;
            })
            .text(d => d.data.name);

        // Mitte-Kreis mit Text "Entities"
        g.append("circle")
            .attr("r", radius * 0.4)
            .attr("fill", "#4682b4")
            .attr("fill-opacity", 0.8)
            .attr("stroke", "#fff")
            .attr("stroke-width", 1.5);

        g.append("text")
            .attr("text-anchor", "middle")
            .attr("font-size", "14px")
            .attr("fill", "white")
            .text("Entities");
    }

    // PDF Export
    $('#export-pdf').on('click', function() {
        if (selectedIds.length === 0) {
            alert('Bitte wählen Sie mindestens eine Rede für den Export aus.');
            return;
        }

        // Deaktiviere den Button während des Exports
        const $button = $(this);
        $button.prop('disabled', true).html('<i class="fas fa-spinner fa-spin"></i> Wird erstellt...');

        // POST-Anfrage zum Erstellen der PDF
        $.ajax({
            url: '/export/pdf',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ ids: selectedIds }),
            success: function(response) {
                $button.prop('disabled', false).html('<i class="fas fa-file-pdf"></i> Als PDF exportieren');

                // Wenn ein Dateiname zurückkommt, PDF in neuem Tab öffnen
                if (response && response.filename) {
                    window.open(response.filename, '_blank');
                } else {
                    alert('PDF konnte nicht erstellt werden.');
                }
            },
            error: function(xhr) {
                $button.prop('disabled', false).html('<i class="fas fa-file-pdf"></i> Als PDF exportieren');

                // Versuche, die Fehlermeldung zu parsen
                let errorMessage = 'Fehler beim Erstellen des PDFs.';
                try {
                    const response = JSON.parse(xhr.responseText);
                    if (response.error) {
                        errorMessage = response.error;
                    }
                } catch (e) {
                }

                alert(errorMessage);
                console.error('Fehler beim Erstellen des PDFs:', xhr.responseText);
            }
        });
    });
</script>
</body>
</html>