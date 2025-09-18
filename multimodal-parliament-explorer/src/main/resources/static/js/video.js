// Construct the video source URL using the fileName variable passed from Freemarker.
var videoSrc = "/videos/" + fileName;

// Build the element IDs using the global variable currentSpeechId
var sourceElement = document.getElementById("mySource_" + currentSpeechId);
if (sourceElement) {
    sourceElement.src = videoSrc;
    var videoElement = document.getElementById("myVideo_" + currentSpeechId);
    if (videoElement) {
        videoElement.load();
    }
} else {
    console.log("Source element not found for speech id:", currentSpeechId);
}
