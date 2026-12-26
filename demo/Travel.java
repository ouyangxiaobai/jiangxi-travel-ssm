import com.ischoolbar.programmer.dao.admin.ScenicDao;
import com.ischoolbar.programmer.entity.admin.Scenic;
import java.nio.file.*;
import java.util.*;
import org.apache.ibatis.session.*;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;

public class Travel {
    static final String[] titles={"八条模拟路线","首页最新路线","标题含「纪念」","行程少于三天","两项条件同时满足","加上预算范围"};
    static final String[] notes={"不加筛选条件","按创建时间倒序，最多六条","仅按标题匹配","三天整不计入结果","纪念  ·  少于三天","纪念  ·  少于三天  ·  预算 100 至 200"};
    static final long[][] expected={{1,2,3,4,5,6,7,8},{8,7,6,5,4,3},{1,3,5,7},{1,2,5,7,8},{1,5,7},{5,7}};
    static final int[] totals={8,6,4,8,4,3};
    public static void main(String[] args) throws Exception {
        UnpooledDataSource ds=new UnpooledDataSource("com.mysql.cj.jdbc.Driver",System.getenv("TRAVEL_URL"),System.getenv("TRAVEL_USER"),System.getenv("TRAVEL_PASSWORD"));
        Configuration cfg=new Configuration(new Environment("demo",new JdbcTransactionFactory(),ds));
        cfg.getTypeAliasRegistry().registerAlias("Scenic",Scenic.class);
        String path="src/config/mybatis/mapper/admin/ScenicMapper.xml";
        try(java.io.InputStream in=Files.newInputStream(Paths.get(path))){
            new XMLMapperBuilder(in,cfg,path,cfg.getSqlFragments()).parse();
        }
        try(SqlSession session=new SqlSessionFactoryBuilder().build(cfg).openSession()){
            ScenicDao dao=session.getMapper(ScenicDao.class);
            for(int i=0;i<6;i++){
                Map<String,Object> q=new HashMap<>();
                if(i==2||i>=4)q.put("title","纪念");
                if(i>=3)q.put("days",3);
                if(i==5){q.put("min",100);q.put("max",200);}
                List<Scenic> rows=i==1?dao.findTop5ByCreateTime():dao.findList(q);
                if(i!=1)rows.sort(Comparator.comparing(Scenic::getId));
                long[] ids=rows.stream().mapToLong(Scenic::getId).toArray();
                int count=i==1?rows.size():dao.getTotal(q);
                System.out.println(titles[i]+Arrays.toString(ids)+" / "+count);
                if(!Arrays.equals(ids,expected[i])||count!=totals[i])throw new AssertionError("结果与示例不一致");
                StringBuilder html=new StringBuilder("<meta charset=utf-8><style>body{background:#fff8ee;margin:45px;font:24px 'Microsoft YaHei';color:#442428}header,strong{color:#a13221}strong{float:right}section{background:white;border-radius:20px;padding:20px 30px;margin-top:26px}p{display:grid;grid-template-columns:13% 39% 16% 16% 16%;padding:11px;margin:0;border-bottom:1px solid #efdace}p:first-child{color:#a13221}</style>");
                html.append("<header>江西红色旅游　 /　 模拟查询报告　　 0"+(i+1)+" / 06</header><h1>"+titles[i]+"<strong>返回 "+rows.size()+" 条</strong></h1>"+notes[i]+(i==1?"":"　　 计数查询 "+count+" 条"));
                html.append("<section><p><span>编号</span><span>模拟路线</span><span>天数</span><span>预算</span><span>创建日</span></p>");
                for(Scenic r:rows)html.append("<p><span>"+r.getId()+"</span><span>"+r.getTitle().replace("&","&amp;").replace("<","&lt;")+"</span><span>"+r.getDays()+"</span><span>"+r.getPrice()+"</span><span>"+new java.text.SimpleDateFormat("MM-dd").format(r.getCreateTime())+"</span></p>");
                Files.write(Paths.get("result"+(i+1)+".html"),html.append("</section>").toString().getBytes("UTF-8"));
            }
        }
    }
}
