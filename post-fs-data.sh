#!/system/bin/sh
# 大师兄和小师妹 - post-fs-data: earliest stage, set fixed adb port before adbd starts
LOG=/data/local/tmp/autostart.log
echo "$(date) post-fs-data start" >> $LOG
setprop service.adb.tcp.port 5555
setprop persist.adb.tcp.port 5555
setprop persist.service.adb.tcp.port 5555
echo "$(date) post-fs-data done port=$(getprop service.adb.tcp.port)" >> $LOG
