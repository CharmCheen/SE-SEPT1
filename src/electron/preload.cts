const electron = require('electron');
const fs = require('fs');
const path = require('path');

electron.contextBridge.exposeInMainWorld('electron', {
    getAppPath: () => electron.ipcRenderer.invoke('get-app-path'),
    getPreloadPath: () => electron.ipcRenderer.invoke('get-preload-path'),
    getCpuUsage: () => electron.ipcRenderer.invoke('get-cpu-usage'),
    getMemoryUsage: () => electron.ipcRenderer.invoke('get-memory-usage'),
    getDiskUsage: () => electron.ipcRenderer.invoke('get-disk-usage'),
    getNetworkUsage: () => electron.ipcRenderer.invoke('get-network-usage'),
    getProcesses: () => electron.ipcRenderer.invoke('get-processes'),
    test: () => console.log('test'),
    ping: () => electron.ipcRenderer.invoke('ping'),
    saveGame: (data: string, filePath: string) => electron.ipcRenderer.invoke('save-game', data, filePath),
    loadGame: (filePath: string) => electron.ipcRenderer.invoke('load-game', filePath),
    showOpenDialog: (options: object) => electron.ipcRenderer.invoke('show-open-dialog', options),
    showSaveDialog: (options: object) => electron.ipcRenderer.invoke('show-save-dialog', options),
})