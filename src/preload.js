const { contextBridge, ipcRenderer } = require('electron')

contextBridge.exposeInMainWorld('SofiaDesktop', {
  version: () => ipcRenderer.invoke('edu:version'),
  platform: process.platform,
  checkUpdate: () => ipcRenderer.invoke('edu:check-update'),
  installUpdate: () => ipcRenderer.invoke('edu:install-update'),
  onUpdateAvailable: (cb) => ipcRenderer.on('edu:update-available', (_e, v) => cb(v)),
  onUpdateDownloaded: (cb) => ipcRenderer.on('edu:update-downloaded', (_e, v) => cb(v)),
  fx: (fn) => ipcRenderer.invoke('edu:fx', fn),
})
