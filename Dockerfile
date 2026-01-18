# ベースイメージ
FROM amazonlinux:2

# 作業ディレクトリ
WORKDIR /app

# 必要なツールと Java 17 のインストール
RUN yum update -y && \
    rpm --import https://yum.corretto.aws/corretto.key && \
    curl -L https://yum.corretto.aws/corretto.repo -o /etc/yum.repos.d/corretto.repo && \
    yum install -y java-21-amazon-corretto-devel && \
    yum clean all

# ログディレクトリ作成
RUN mkdir -p /app/logs

# アプリケーション JAR をコンテナにコピー
# build.gradle の場合、通常 build/libs に生成される
COPY build/libs/*.jar app.jar

# JAR 実行
ENTRYPOINT ["java", "-jar", "app.jar"]
