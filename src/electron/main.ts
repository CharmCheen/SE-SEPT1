import { app, BrowserWindow, ipcMain, dialog } from 'electron';
import path from 'path';
import fs from 'fs';
import { isDev } from './util.js';
import { getPreloadPath } from './pathResolver.js';

app.on('ready', () => {
    // Register the IPC handlers
    ipcMain.handle('ping', () => 'pong')
    ipcMain.handle('get-preload-path', () => getPreloadPath());

    ipcMain.handle('save-game', async (_event, data: string, filePath: string) => {
        try {
            fs.writeFileSync(filePath, data, 'utf-8');
            return { success: true };
        } catch (e: unknown) {
            let msg: string;
            if (typeof e === 'object' && e && 'message' in e && typeof (e as { message: unknown }).message === 'string') {
                msg = (e as { message: string }).message;
            } else {
                msg = String(e);
            }
            return { success: false, error: msg };
        }
    });
    ipcMain.handle('load-game', async (_event, filePath: string) => {
        try {
            const data = fs.readFileSync(filePath, 'utf-8');
            return { success: true, data };
        } catch (e: unknown) {
            let msg: string;
            if (typeof e === 'object' && e && 'message' in e && typeof (e as { message: unknown }).message === 'string') {
                msg = (e as { message: string }).message;
            } else {
                msg = String(e);
            }
            return { success: false, error: msg };
        }
    });
    ipcMain.handle('show-open-dialog', async (_event, options: object) => {
        const win = BrowserWindow.getFocusedWindow();
        const result = await dialog.showOpenDialog(win!, options);
        return result;
    });
    ipcMain.handle('show-save-dialog', async (_event, options: object) => {
        const win = BrowserWindow.getFocusedWindow();
        const result = await dialog.showSaveDialog(win!, options);
        return result;
    });

    const mainWindow = new BrowserWindow({
        webPreferences: {
            sandbox: false,
            preload: getPreloadPath(),
            contextIsolation: true, // 必须为 true
            nodeIntegration: false  // 必须为 false
        }
    });
    if (isDev()) {
        mainWindow.loadURL('http://localhost:5123');//开发环境下使用vite启动的react项目
    } else {
        mainWindow.loadFile(path.join(app.getAppPath() + '/dist-react/index.html'));//生产环境下加载打包后的文件
    }
})