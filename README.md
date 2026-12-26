# 江西红色旅游网站｜SSM 景点查询实验

[99源码网 · 项目介绍](https://ym.maptoface.com/archives/60939)

这里用 JDK 8、MyBatis 和 MySQL 5.7 跑了六组查询。图片来自新增的本地报告，路线与金额均为虚构数据。原站的登录、上传、评论和完整页面没有联调。

## 1　列表两条，总数怎么是三？

![从八条模拟路线开始](docs/1.jpg)

先在旅游网站的景点表放入八条虚构路线。每条路线都有天数、预算和创建日期。后面每张图只看条件变化后还剩哪些编号。

## 2　方法叫前五，却返回六条

![先看排序，再看条数](docs/2.jpg)

首页按创建时间倒序查询。编号 8 最近创建，排在首位，编号 3 排在第六。虽然方法名里写着五，查询实际取了六条。

## 3　只查标题里的「纪念」

![关键词命中四条](docs/3.jpg)

输入纪念两个字，命中的编号是 1、3、5、7。此时列表长度和总数都是四。先记住编号 3，它的行程刚好是三天。

## 4　三天的路线去哪了？

![少于三天不含第三天](docs/4.jpg)

清空关键词，设置行程少于三天。一日和两日路线共五条，三天整的路线被排除。计数查询遗漏天数条件，仍然显示八条。

## 5　把两个条件放在一起

![同一组条件，两个结果](docs/5.jpg)

再加回纪念两个字，原来的四条里，编号 3 因为行程三天被排除。列表剩下 1、5、7，计数却仍是四。

## 6　最后只剩两条路线

![多出来的是编号 3](docs/6.jpg)

预算选一百到二百，两个端点都算。编号 5 和 7 刚好压在边界上。编号 3 预算符合但天数超出，计数仍把它算了进去。


## 从景点列表追到查询映射

HomeIndexController 将首页景点放进 scenicList，首页 JSP 遍历这个列表。实际返回上限由 ScenicMapper.xml 里的 findTop5ByCreateTime 决定。八条记录的创建日期各不相同，倒序取六条得到 8 至 3。这里展示的是查询结果，页面最终展示几张卡片还要看模板与样式。

    SELECT * FROM scenic ORDER BY createTime DESC LIMIT 0,6;

列表查询 findList 与计数查询 getTotal 都接受标题和预算条件，只有前者判断 days。下面两条 SQL 可以在模拟库里独立复核最后一张图。

    SELECT id FROM scenic WHERE title LIKE '%纪念%' AND price BETWEEN 100 AND 200 AND days < 3 ORDER BY id;
    SELECT COUNT(*) FROM scenic WHERE title LIKE '%纪念%' AND price BETWEEN 100 AND 200;

## 为什么要在分页前核对总数

假设每页两条，计数为三时界面可能出现第二页。列表实际只有两条，第二页就无内容。报告没有传入分页参数，因此这里能直接比较全部匹配项与计数。为了便于阅读，报告按编号整理普通列表，首页保留查询顺序。

若业务希望两个查询结果一致，可以把标题、预算、天数提成同一段 MyBatis 条件，让两个查询共同引用，只给列表添加排序和分页。修改后，后三组计数应分别为 5、3、2，并同步调整 demo/Travel.java 的 totals 断言。仓库保留原有计数差异供复现，标题匹配改用参数绑定。

## Windows 本地运行

准备 JDK 8、Maven 与隔离的 MySQL 5.7。在仓库根目录打开 MySQL 客户端，用 UTF-8 编码读入脚本。仅使用新建空库。

    CREATE DATABASE travel_demo CHARACTER SET utf8mb4;
    USE travel_demo;
    SOURCE schema.sql
    SOURCE demo.sql

准备仅有该库 SELECT 权限的本地用户。在项目根目录打开 PowerShell，下载演示依赖并编译。Spring Context 用于源码中的注解。

    mvn dependency:copy "-Dartifact=org.mybatis:mybatis:3.5.19" "-DoutputDirectory=lib"
    mvn dependency:copy "-Dartifact=mysql:mysql-connector-java:8.0.28" "-DoutputDirectory=lib"
    mvn dependency:copy "-Dartifact=org.springframework:spring-context:5.0.0.RELEASE" "-DoutputDirectory=lib"
    New-Item -ItemType Directory -Force build
    $src='src/com/ischoolbar/programmer'
    javac -encoding UTF-8 -proc:none -cp "lib/*" -d build demo/Travel.java "$src/dao/admin/ScenicDao.java" "$src/entity/admin/Scenic.java"
    $env:TRAVEL_URL='jdbc:mysql://127.0.0.1:3306/travel_demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8'
    $cred=Get-Credential -Message '本地只读账户'
    $env:TRAVEL_USER=$cred.UserName
    $env:TRAVEL_PASSWORD=$cred.GetNetworkCredential().Password
    java -cp "build;src;lib/*" Travel
    Remove-Item Env:TRAVEL_PASSWORD
    Start-Process ./result6.html

程序核对每一组的编号与数量，生成 result1.html 至 result6.html。如果映射文件找不到，请确认当前目录包含 src/config。若标题查询为空，请检查模拟数据导入时的字符集。

## 项目内容与许可

src 包含景点、美食、酒店、攻略、评论等模块的 Java 源码与 XML 映射，WebContent 保留 JSP 模板，schema.sql 提供 26 张表结构，demo.sql 仅插入八条模拟景点。原工程依赖文件名见 dependencies.txt。未包含旧版二进制库、上传目录、原始业务记录及前端静态资源。数据库凭据已清空，无预设演示登录账号。上述步骤运行查询报告，完整站点需另配依赖和资源。仅供本地隔离学习。

自有代码采用 MIT 许可，见 LICENSE。原作者署名及第三方声明按原文件保留。
