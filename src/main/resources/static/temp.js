import { bytesToString } from "./data.js";
import { DynamicListData, setElementVisibility } from "./elements.js";
import { registerSseListener } from "./sse.js";

const EVENT_NAME = "temp";

const tempToLabel = t => (t.name !== null ? t.name : "<unnamed>") + (t.label !== null ? ` (${t.label})` : "");
const tempToValue = t => `${t.temp / 1000} °C`;

// group - temps
const temps = new DynamicListData("temp-temp", tempToLabel, tempToValue);

registerSseListener(EVENT_NAME, update);

function update(data) {
    const visible = data !== null && Array.isArray(data) && data.length !== 0;
    setElementVisibility("temp", visible);
    if (!visible) { return; }

    updateTemps(data);
}

function updateTemps(data) {
    temps.update(data);
}
