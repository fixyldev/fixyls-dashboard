import { bytesToString } from "./data.js";
import { Data, setElementVisibility } from "./elements.js";
import { registerSseListener } from "./sse.js";

const EVENT_NAME = "memory";

// group - ram
const totalMemory = new Data("memory-ram-total", bytesToString);
const usedMemory = new Data("memory-ram-used", bytesToString);
const freeMemory = new Data("memory-ram-free", bytesToString);

// group - swap
const totalSwap = new Data("memory-swap-total", bytesToString);
const usedSwap = new Data("memory-swap-used", bytesToString);

registerSseListener(EVENT_NAME, update);

function update(data) {
    const visible = data !== null;
    setElementVisibility("memory", visible);
    if (!visible) { return; }

    updateRam(data);
    updateSwap(data);
}

function updateRam(data) {
    const visible = (
        data.totalMemory !== null
        || data.freeMemory !== null
        || data.availableMemory !== null
    );

    setElementVisibility("memory-ram", visible);
    if (!visible) { return; }

    totalMemory.update(data.totalMemory);
    usedMemory.update((data.totalMemory === null || data.availableMemory === null)
        ? null
        : data.totalMemory - data.availableMemory);
    freeMemory.update(data.freeMemory);
}

function updateSwap(data) {
    const visible = (
        data.totalSwap !== null
        || data.freeSwap !== null
    );

    setElementVisibility("memory-swap", visible);
    if (!visible) { return; }

    totalSwap.update(data.totalSwap);
    usedSwap.update((data.totalSwap === null || data.freeSwap === null)
        ? null
        : data.totalSwap - data.freeSwap);
}
