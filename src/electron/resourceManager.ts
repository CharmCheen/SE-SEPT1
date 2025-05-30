import {cpuUsage } from 'os-utils';

const POLLING_INTERVAL = 1000;
export function pollResource(){
    setInterval(async () => {
       const cpuUsage = await getCpuUsage();
       console.log(`CPU Usage: ${cpuUsage}%`);
    }, POLLING_INTERVAL);
}

function getCpuUsage() {
   return new Promise((resolve) => {
    cpuUsage(resolve);
 });
}