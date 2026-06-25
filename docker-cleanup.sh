#!/bin/bash
# WellCalm - Docker Cleanup & Health Check
# Cron: 0 3 * * 0 /opt/wellcalm/docker-cleanup.sh >> /var/log/wellcalm-cleanup.log 2>&1

set -e

COMPOSE_DIR="$(cd "$(dirname "$0")" && pwd)"
LOG_DATE=$(date '+%Y-%m-%d %H:%M:%S')

echo "=============================="
echo "[$LOG_DATE] Docker cleanup başlıyor..."
echo "=============================="

# Disk durumu - önce
echo "[ÖNCE] Disk kullanımı:"
df -h / | tail -1
docker system df

# Temizlik - VOLUMES HİÇBİR ZAMAN SİLİNMEZ (PostgreSQL datası)
echo ""
echo "Kullanılmayan image'lar siliniyor..."
docker image prune -af

echo "Build cache siliniyor..."
docker builder prune -af

echo "Kullanılmayan network'ler siliniyor..."
docker network prune -f

# Disk durumu - sonra
echo ""
echo "[SONRA] Disk kullanımı:"
df -h / | tail -1
docker system df

# Sağlık kontrolü - duran container'ları yeniden başlat
echo ""
echo "Container sağlık kontrolü..."
cd "$COMPOSE_DIR"

SERVICES=(postgres kafka zookeeper api-gateway auth-service core-service admin-service payment-service mail-service report-service web-app)

for svc in "${SERVICES[@]}"; do
    STATUS=$(docker compose ps --status running "$svc" 2>/dev/null | grep "$svc" | wc -l)
    if [ "$STATUS" -eq 0 ]; then
        echo "[$svc] DURMUŞ - yeniden başlatılıyor..."
        docker compose up -d "$svc"
        echo "[$svc] Başlatıldı."
    else
        echo "[$svc] OK"
    fi
done

echo ""
echo "[$LOG_DATE] Cleanup tamamlandı."
