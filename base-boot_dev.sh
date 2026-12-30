#!/usr/bin/env bash

# 开发环境-基础服务

# 定义参数

# 当前日期
NOW_DATE=$(date +%Y%m%d)

# 仓库地址
GIT_URL="http://gogs-git.hztywl.cn/zhousw/base-boot.git"
# 源码路径
CODE_PATH="/home/webdev/code/base-boot"
# 构建产物
JAR_PATH="$CODE_PATH/api/target/*.jar"
# 部署路径
DEPLOY_PATH="/home/webdev/webapps/saas/base-boot-8767"
# 项目分支
BRANCH="dev"
# 配置文件激活
PROFILES="dev"

# 进程ID
CURRENT_PID="$DEPLOY_PATH/pid"

# JVM运行参数
# run with server mode
JAVA_OPTS=(-server)
# jvm memory config
JAVA_OPTS+=(-Xms512M -Xmx512M -XX:MetaspaceSize=256M -XX:MaxMetaspaceSize=256M -XX:+UseG1GC -XX:MaxGCPauseMillis=100 -XX:+ParallelRefProcEnabled)
# GC 日志
JAVA_OPTS+=("-XX:ErrorFile=$DEPLOY_PATH/logs/hs_err_pid_%p.log" "-Xloggc:$DEPLOY_PATH/logs/gc-$NOW_DATE.log")

# when out-of-memory save heap dump
JAVA_OPTS+=(-XX:+HeapDumpOnOutOfMemoryError "-XX:HeapDumpPath=$DEPLOY_PATH/temp/.")

# use G1 collector with JDK 1.8
JAVA_OPTS+=(-XX:G1HeapRegionSize=16m -XX:G1ReservePercent=25 -XX:InitiatingHeapOccupancyPercent=30)
# other config
JAVA_OPTS+=(-Dloader.path=libs "-Dspring.profiles.active=${PROFILES}")

# Spring运行参数
SPRING_OPTS=(--application.log.level=DEBUG "--spring.profiles.active=${PROFILES}")
# 应用程序的上下文路径
SPRING_OPTS+=(--server.servlet.context-path=/boot)

# 停止程序等待时间(秒)
SHUTDOWN_WAIT_SECONDS=20

# 日志存放路径
LOG_PATH="$DEPLOY_PATH/out.log"

# 进程ID
pid() {
  local candidate found=""
  for candidate in ${1:-$(pgrep -x java)}; do
    awk -v RS='\0' -v jar="$DEPLOY_PATH/current.jar" '
      NR == 1 && $0 !~ /(^|\/)java$/ { exit }
      previous == "-jar" { matched = ($0 == jar); exit }
      { previous = $0 }
      END { exit !matched }
    ' "/proc/$candidate/cmdline" 2>/dev/null || continue
    if [[ -n "$found" ]]; then
      echo "Multiple application processes found for $DEPLOY_PATH/current.jar" >&2
      return 1
    fi
    found=$candidate
  done
  printf '%s\n' "$found"
}

# 构建项目
build() {
  if [[ ! -e "$CODE_PATH/.git" ]]; then
    git clone "$GIT_URL" "$CODE_PATH" >&2 || return 1
  fi

  # 更新代码，打包&构建项目
  (
    cd "$CODE_PATH" &&
      git checkout "$BRANCH" &&
      git pull &&
      mvn clean install -U -P "$BRANCH" -Dmaven.test.skip=true
  ) >&2 || return 1

  local target jars=("${JAR_PATH%/*}"/${JAR_PATH##*/})
  if [[ ${#jars[@]} -ne 1 || ! -f "${jars[0]}" || ! -s "${jars[0]}" ]]; then
    echo "Expected one non-empty application jar matching $JAR_PATH" >&2
    return 1
  fi
  mkdir -p -- "$DEPLOY_PATH/build" || return 1
  target=$(mktemp "$DEPLOY_PATH/build/base-api_$(date +%Y%m%d_%H%M%S)_XXXXXX.jar") || return 1
  if ! cp -p -- "${jars[0]}" "$target"; then
    rm -f -- "$target"
    return 1
  fi
  printf '%s\n' "$target"
}

# 启动项目
start() (
  local pid
  pid=$(pid) || return 1
  if [[ -n "$pid" ]]; then
    echo "Application is already running (pid: $pid)"
    return 0
  fi
  if [[ ! -f "$DEPLOY_PATH/current.jar" || ! -s "$DEPLOY_PATH/current.jar" ]]; then
    echo "Application jar is missing or empty: $DEPLOY_PATH/current.jar" >&2
    return 1
  fi
  cd "$DEPLOY_PATH" && mkdir -p logs temp || return 1
  # 清空日志并启动项目
  nohup java "${JAVA_OPTS[@]}" -jar "$DEPLOY_PATH/current.jar" \
    "${SPRING_OPTS[@]}" > "$LOG_PATH" 2>&1 < /dev/null &
  pid=$!
  if ! printf '%s\n' "$pid" > "$CURRENT_PID"; then
    kill "$pid" 2>/dev/null
    return 1
  fi
  sleep 2
  if [[ $(pid "$pid") == "$pid" ]]; then
    echo "Application process started (pid: $pid). Log: $LOG_PATH"
    return 0
  fi
  echo "Application failed to start. Log: $LOG_PATH" >&2
  rm -f -- "$CURRENT_PID"
  return 1
)

# 停止项目
stop() {
  local pid deadline
  pid=$(pid) || return 1
  if [[ -z "$pid" ]]; then
    rm -f -- "$CURRENT_PID"
    return
  fi
  echo "Stopping application (pid: $pid)"
  if ! kill "$pid" && [[ $(pid "$pid") == "$pid" ]]; then
    return 1
  fi
  deadline=$((SECONDS + SHUTDOWN_WAIT_SECONDS))
  while (( SECONDS < deadline )) && [[ $(pid "$pid") == "$pid" ]]; do
    sleep 1
  done
  # 超时后仍需校验进程身份
  if [[ $(pid "$pid") == "$pid" ]]; then
    if ! kill -KILL "$pid" && [[ $(pid "$pid") == "$pid" ]]; then
      return 1
    fi
    sleep 1
  fi
  [[ -z $(pid "$pid") ]] && rm -f -- "$CURRENT_PID"
}

case ${1:-} in
build)
  jar=$(build) && ln -sfT -- "$jar" "$DEPLOY_PATH/current.jar"
  ;;

deploy)
  jar=$(build) && stop && ln -sfT -- "$jar" "$DEPLOY_PATH/current.jar" && start
  ;;

start)
  start
  ;;

restart)
  stop && start
  ;;

stop)
  stop
  ;;

*)
  echo "only support [ build deploy start restart stop ]" >&2
  exit 1
  ;;
esac
