package com.eouser.bloxium;

interface IBloxiumShizukuService {
    int uid() = 1;
    String probe() = 2;
    String writeFastFlags(String jsonText) = 3;
    String restoreBackup() = 4;
    String forceStopRoblox() = 5;
    void destroy() = 16777114;
}
