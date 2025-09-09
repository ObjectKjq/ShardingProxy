## Proxy数据库读写分离和分库分表

### Sharding-Proxy安装和配置
```shell
# 1. 拉取最新镜像
docker pull apache/shardingsphere-proxy:5.5.2
# 2. 配置global.yaml(全局配置)和database-*.yaml(局部配置)。先启动容器把配置文件拷贝出来
docker run -d --name tmp --entrypoint=bash apache/shardingsphere-proxy
docker cp tmp:/opt/shardingsphere-proxy/conf /root/work/sharding/conf
docker rm tmp
# 3. 启动sharding-proxy，先在conf下global.yaml(全局配置)和database-*.yaml(局部配置)。把mysql-connector-j8.0.33数据库驱动放到ext-lib文件夹下
docker run -d --name sharding-proxy \
    -v /root/work/sharding/conf:/opt/shardingsphere-proxy/conf \
    -v /root/work/sharding/ext-lib:/opt/shardingsphere-proxy/ext-lib \
    -e PORT=3308 -p 3308:3308 apache/shardingsphere-proxy:5.5.2
# 4. 使用navicat连接sharding-proxy，用户名root，密码root
```

### 读写分离配置
```yaml
# database-readwrite-splitting.yaml配置一主多从的读写分离
databaseName: test # 逻辑数据库名字

dataSources:
  ds0:
    url: jdbc:mysql://192.168.50.41:3306/test?useSSL=false
    username: root
    password: test1
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1
  ds1:
    url: jdbc:mysql://192.168.50.42:3306/test?useSSL=false
    username: root
    password: test1
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1
  ds2:
    url: jdbc:mysql://192.168.50.43:3306/test?useSSL=false
    username: root
    password: test1
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1
  

rules:
  - !READWRITE_SPLITTING
    dataSourceGroups:
      ds:
        writeDataSourceName: ds0
        readDataSourceNames:
          - ds1
          - ds2
        loadBalancerName: random
    loadBalancers:
      random:
        type: RANDOM
  # 把所有的逻辑表注册到sharding上
  - !SINGLE
    tables:
      - "*.*"
```
### 读写分离+分表不分库
```yaml
databaseName: test

dataSources:
 ds0:
   url: jdbc:mysql://192.168.50.41:3306/test?useSSL=false
   username: root
   password: test1
   connectionTimeoutMilliseconds: 30000
   idleTimeoutMilliseconds: 60000
   maxLifetimeMilliseconds: 1800000
   maxPoolSize: 50
   minPoolSize: 1
 ds1:
   url: jdbc:mysql://192.168.50.42:3306/test?useSSL=false
   username: root
   password: test1
   connectionTimeoutMilliseconds: 30000
   idleTimeoutMilliseconds: 60000
   maxLifetimeMilliseconds: 1800000
   maxPoolSize: 50
   minPoolSize: 1
 ds2:
   url: jdbc:mysql://192.168.50.43:3306/test?useSSL=false
   username: root
   password: test1
   connectionTimeoutMilliseconds: 30000
   idleTimeoutMilliseconds: 60000
   maxLifetimeMilliseconds: 1800000
   maxPoolSize: 50
   minPoolSize: 1

rules:
- !READWRITE_SPLITTING
 dataSourceGroups:
   dst1:
     writeDataSourceName: ds0
     readDataSourceNames:
       - ds1
       - ds2
     loadBalancerName: random
 loadBalancers:
   random:
     type: RANDOM

- !SHARDING
  tables:
    t_goods:
      actualDataNodes: dst1.t_goods_${1..2}
      # 指定分片策略 约定gid值是偶数添加到goods_1表，如果gid是奇数添加到goods_2表
      tableStrategy:
        standard:
          shardingColumn: gid
          shardingAlgorithmName: t_goods_inline
      # 指定goods表 主键gid 生成策略为 SNOWFLAKE
      keyGenerateStrategy:
        column: gid
        keyGeneratorName: snowflake
  defaultDatabaseStrategy:
    none:
  defaultTableStrategy:
    none:
 
  shardingAlgorithms:
    t_goods_inline:
      type: INLINE
      props:
        algorithm-expression: t_goods_$->{gid % 2 + 1}
 
  keyGenerators:
    snowflake:
      type: SNOWFLAKE
# 把所有的逻辑表注册到sharding上
- !SINGLE
  tables:
    - "*.*"
```

### 读写分离+分库分表
```yaml
databaseName: test

dataSources:
  ds0:
    url: jdbc:mysql://192.168.50.41:3306/test?useSSL=false
    username: root
    password: test1
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1
  ds1:
    url: jdbc:mysql://192.168.50.42:3306/test?useSSL=false
    username: root
    password: test1
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1
  ds2:
    url: jdbc:mysql://192.168.50.43:3306/test?useSSL=false
    username: root
    password: test1
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1
  # 主数据源
  dst2:
    url: jdbc:mysql://192.168.50.70:3306/test
    username: root
    password: Dxzw@1234.
    connectionTimeoutMilliseconds: 30000
    idleTimeoutMilliseconds: 60000
    maxLifetimeMilliseconds: 1800000
    maxPoolSize: 50
    minPoolSize: 1

rules:
- !READWRITE_SPLITTING
  dataSourceGroups:
    dst1:
      writeDataSourceName: ds0
      readDataSourceNames:
        - ds1
        - ds2
      loadBalancerName: random
  loadBalancers:
    random:
      type: RANDOM

- !SHARDING
  tables:
    t_goods:
      actualDataNodes: dst1.t_goods_${1..2},dst2.t_goods_${1..2}
      # 指定分片策略 约定gid值是偶数添加到goods_1表，如果gid是奇数添加到goods_2表
      tableStrategy:
        standard:
          shardingColumn: gid
          shardingAlgorithmName: t_goods_inline
      # 指定goods表 主键gid 生成策略为 SNOWFLAKE
      keyGenerateStrategy:
        column: gid
        keyGeneratorName: snowflake
  defaultDatabaseStrategy:
    standard:
      shardingColumn: user_id
      shardingAlgorithmName: database_inline
  defaultTableStrategy:
    none:
 
  shardingAlgorithms:
    t_goods_inline:
      type: INLINE
      props:
        algorithm-expression: t_goods_$->{gid % 2 + 1}
    database_inline:
      type: INLINE
      props:
        algorithm-expression: dst$->{user_id % 2 + 1}
 
  keyGenerators:
    snowflake:
      type: SNOWFLAKE
# 把所有的逻辑表注册到sharding上
- !SINGLE
  tables:
    - "*.*"
```