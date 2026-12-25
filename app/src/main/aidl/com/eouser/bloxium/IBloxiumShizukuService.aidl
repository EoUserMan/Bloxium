package com.eouser.bloxium;

interface IBloxiumShizukuService {
    int uid();
    String probe();
    String writeFastFlags(String jsonText);
    String restoreBackup();
    String forceStopRoblox();
    void destroy() = 16777114;
}
