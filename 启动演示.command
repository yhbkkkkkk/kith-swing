#!/bin/bash
# ============================================================
# Kith（同频）一键启动脚本
# 双击运行：初始化 MySQL -> 建库灌数据 -> 编译 -> 启动 Swing 界面
# ============================================================
cd "$(dirname "$0")"
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
MYSQL_HOME="$HOME/IdeaProjects/.local/mysql"
DATA_DIR="$HOME/IdeaProjects/.local/mysql-data"
SOCKET="/tmp/kith_mysql.sock"
PID_FILE="$HOME/IdeaProjects/.local/mysql.pid"
PORT=3306
FIRST_INIT=0

if [ ! -x "$MYSQL_HOME/bin/mysqld" ]; then
  echo "未找到 MySQL 程序：$MYSQL_HOME"
  read -n 1
  exit 1
fi

# 1. 首次使用：初始化数据目录（root 空密码，仅本机访问）
if [ ! -d "$DATA_DIR" ]; then
  echo "首次运行，正在初始化 MySQL 数据目录..."
  "$MYSQL_HOME/bin/mysqld" --initialize-insecure \
    --basedir="$MYSQL_HOME" --datadir="$DATA_DIR"
  FIRST_INIT=1
fi

# 2. 端口未监听则启动 mysqld
if ! lsof -i :$PORT -sTCP:LISTEN >/dev/null 2>&1; then
  echo "正在启动 MySQL..."
  nohup "$MYSQL_HOME/bin/mysqld" \
    --basedir="$MYSQL_HOME" --datadir="$DATA_DIR" \
    --port=$PORT --socket="$SOCKET" --pid-file="$PID_FILE" \
    --mysqlx=OFF \
    > "$HOME/IdeaProjects/.local/mysql.out" 2>&1 &
fi

# 3. 等待数据库就绪（最多 30 秒）
READY=0
for i in $(seq 1 30); do
  if "$MYSQL_HOME/bin/mysqladmin" --socket="$SOCKET" ping >/dev/null 2>&1; then
    READY=1
    break
  fi
  sleep 1
done
if [ "$READY" != "1" ]; then
  echo "MySQL 启动失败，查看日志：$HOME/IdeaProjects/.local/mysql.out"
  read -n 1
  exit 1
fi

# 4. 首次初始化后建库并灌入演示数据
if [ "$FIRST_INIT" = "1" ]; then
  echo "正在建库并导入演示数据..."
  "$MYSQL_HOME/bin/mysql" --socket="$SOCKET" -u root < sql/init.sql
fi

# 5. 检查 JDBC 驱动，缺失则自动下载（GitHub 仓库不含该 jar）
JAR="lib/mysql-connector-j-8.4.0.jar"
if [ ! -f "$JAR" ]; then
  echo "未找到 JDBC 驱动，正在自动下载..."
  mkdir -p lib
  curl -L --fail -o "$JAR" \
    "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar"
  if [ $? != 0 ]; then
    echo "驱动下载失败，请检查网络后重试"
    read -n 1
    exit 1
  fi
fi

# 6. 编译 Java 源码
echo "正在编译 Java 源码..."
mkdir -p out
$JAVA_HOME/bin/javac -encoding UTF-8 \
  -cp "lib/mysql-connector-j-8.4.0.jar" -d out $(find src -name "*.java")
if [ $? != 0 ]; then
  echo "编译失败"
  read -n 1
  exit 1
fi

# 7. 启动 Swing 程序
echo "正在启动 Kith..."
$JAVA_HOME/bin/java -cp "out:lib/mysql-connector-j-8.4.0.jar" com.kith.Main
