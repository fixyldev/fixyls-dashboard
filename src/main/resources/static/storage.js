import { bytesToString } from "./data.js";
import { DynamicListData, setElementVisibility } from "./elements.js";
import { registerSseListener } from "./sse.js";

const EVENT_NAME = "storage";

const mountToLabel = m => m.mount;
const mountToLabelTooltip = m => `${m.device} - ${m.filesystem}`;
const mountToValue = m => {
    if (m.capacity == null) {
        return "";
    }

    let total = bytesToString(m.capacity.total);
    let usable = bytesToString(m.capacity.usable);

    return `${usable} / ${total} available`;
};

// group - mounts
const mounts = new DynamicListData("storage-mount", mountToLabel, mountToValue, mountToLabelTooltip);

registerSseListener(EVENT_NAME, update);

function update(data) {
    const visible = data !== null && Array.isArray(data) && data.length !== 0;
    setElementVisibility("storage", visible);
    if (!visible) { return; }

    updateMounts(data);
}

function updateMounts(data) {
    mounts.update(data);
}
