#调用算法约定：
+ 1：调用某个算法，输入包括：
 - 工程id(project_id) long类型，
 - 流程id(flow_id) long类型，
 - 流程实例id(flow_instance_id) long类型，
 - 算法 node_id（long类型，有可能某个流程使用到相同算法，例如使用到多次变量设定），
 - 节点实例id(node_instance_id)，
 - 父节点实例id(parent_node_instance_id)， 子流程算子（parent_node_instance_id > 0）,非子流程算子（parent_node_instance_id = -1）
 - 流程处理器类型 flow_event_loop_type，int类型,  1=建模流程，2=发布流程类型， 3=子流程类型
 - 流程类型(flow_type) FULL、PART 等等
 - 计算类型(calc_type) HIGH_PERFORM(高性能), CLUSTER(集群)
 - 租户id(tenant_id)
 - 应用id(app_id), -1=建模无应用id, 大于0（应用中心应用id）
 - 是否开启缓存(cache, 0=只写入100条数据至clickhouse, 1=写入所有数据clickhouse,  -1=不支持(静态数据输入，kafka输入等)
 - 前端页面配置参数(param_data)
 - 上一个算法输出结果作为参数(previous_data)
 - 生成流程参数（prop_expressions， 算法右键可以配置设置流程参数）
 - 流程参数(props)
---
+ 2：算法上一个节点的输出会作为下一个节点的输入
+ 3: 接收算法节点数据的queue： ai.modeling.result(当flow_type=1), ai.modeling.result_publish(当flow_type==2), ai.modeling.result_sub(当flow_type==3)
+ 4: 调用某个算法节点请求约定：
 - 1. 调用算法参数会传table_name 和 data_frame_name, 算法执行之后输出table_name, data_frame_name 无论开启缓存与否，均有输出
 - 2. 当算法table_name 和 data_frame_name 参数均存在的时候，优先 data_frame_name
---
+ 5.使用post请求，body进行传输，输入格式如下：
```
{
    "project_id": 1,
    "flow_id": 100,
    "flow_instance_id": 1,
    "node_id": 11,
    "node_instance_id": 1,
    "parent_node_instance_id": -1,
    "flow_event_loop_type': 1,
    "flow_type”: "FULL",
    "tenant_id": 1,
    "app_id": 1,
    "cache" : 0,                 // 0=只写入100条数据至clickhouse, 1=写入所有数据clickhouse,  -1=不支持(静态数据输入，kafka输入等)
    "param_data": {
        "key1": val1  			//前端页面配置参数（对应的key 含义，具体节点具体说明）
        "key2": "val2"
    },
    "previous_data": {
         //上一个节点输出参数result，全部填充到 previous_data
    },
    "prop_expressions": ["a = column1 + column2", "d = 1 + column3 * column4']  //计算流程参数表达式
    "props": { 
        "k1": val1,    // 流程参数1 (支持字符串，数值，boolean类型)
        "k2": val2,    // 流程参数2 (支持字符串，数值，boolean类型)
        "k3": val3     // 流程参数3 (支持字符串，数值，boolean类型)
    }
}
```
返回结果:
```
{
    "code":200,
    "message" : "非200，异常内容",
    "data" : 数据， 暂时用不到
}
```
---
+ 6.非数据分割算法执行结果推送到mq，数据格式:
```
{
    "project_id": 1,
    "flow_id": 100,
    "flow_instance_id": 1,
    "node_id": 11,
    "node_instance_id": 1,
    "parent_node_instance_id": -1,
    "flow_event_loop_type': 1,
    "status" : 0 // 0=执行正常，非0就是异常
    "message": "异常原因",
    "warning": "告警内容",
    "result": {
        "spend": 10, //算法耗时，毫秒
        //算法运行结果放置此处, 如果开始缓存写入clickhouse, 把collection写入table_info结构里面
        "table_info" : {
            "xxx_table_name" : {
                "column":  ["column1", "column2"],    // 如果开启cache, clickhouse列
                "count" : 100                         // clickhouse的行数量
            }
        },
        "column_info": {
            "table_name": [
              {
                 "columnName": "列名称1",
                 "type":"double"
              }, {
                 "columnName": "列名称1",
                 "type":"double"
              }]
        },
        // 非数据分割:table_name
        "table_name": "xxx_table_name",
        "data_frame_name": "xxxxx"，
        "props" : {
             "key1": "value1",
             "key2": "value2",
          }
    }
}
```
+ 7.检测算法是否执行， 输入body结构如下
```
{
    "tenant_id": 1,
    "project_id": 1,
    "flow_id": 100,
    "flow_instance_id": 1,
    "node_id": 11,
    "node_instance_id": 1,
    "app_id": 1,
}
```
返回结构
```
{
    "code":200,
    "message" : "非200，异常内容",
    "data" :  true //true= 正在执行， false=没有执行
}
```
+ 8.数据分割算法结果推送mq，把对应的分割的表名称显示出来, 例如：
```
  {
   "project_id": 1,
   "flow_id": 100,
   "flow_instance_id": 1,
   "node_id": 11,
   "node_instance_id": 1,
   "parent_node_instance_id": -1,
   "flow_event_loop_type': 1,
   "status" : 0 // 0=执行正常，非0就是异常
   "message": "异常原因",
   "warning": "告警内容",
   "result": {
        "spend": 10, //算法耗时，毫秒
        //算法运行结果放置此处, 如果开始缓存写入clickhouse, 把collection写入table_info结构里面
        "table_info" : {
              "table_name_1" : {
                   "column":  ["column1", "column2"],    // 如果开启cache, clickhouse列
                   "count" : 100                        // clickhouse的数量
              },
              "table_name_2" : {
                   "column":  ["column1", "column2"],    // 如果开启cache, clickhouse列
                   "count" : 100                        // clickhouse的数量
              }
        },
        "column_info": {
           "test_table_name": [
             {
               "columnName": "列名称1",
               "type":"double"
             }, {
               "columnName": "列名称1",
               "type":"double"
             }],
           "train_table_name": [
            {
               "columnName": "列名称1",
               "type":"double"
            }, {
               "columnName": "列名称1",
               "type":"double"
           }]
        },
        // 数据分:test_table, train_table
        "test_table_name": "table_name_1",
        "train_table_name": "table_name_2",
        "train_data_frame_name": "xxxxx",
        "test_data_frame_name": "xxxxx",
        "props"：{
             "key1": "value1",
             "key2": "value2",
        }
      }
   }
```
+ 8.python扩展编程推送mq结构, 例如：
```
   {
   "project_id": 1,
   "flow_id": 100,
   "flow_instance_id": 1,
   "node_id": 11,
   "node_instance_id": 1,
   "parent_node_instance_id": -1,
   "flow_event_loop_type': 1,
   "status" : 0 // 0=执行正常，非0就是异常
   "message": "异常原因",
   "warning": "告警内容",
   "spend": 10, //算法耗时，毫秒
   "result": {
        //算法运行结果放置此处, 如果开始缓存写入clickhouse, 把collection写入table_info结构里面
       "table_info" : {
           "table_name_1" : {
               "column":  ["column1", "column2"],    // 如果开启cache, clickhouse列
               "count" : 100                        // clichouse的数量
           },
           "table_name_2" : {
               "column":  ["column1", "column2"],    // 如果开启cache, clickhouse列
               "count" : 100                        // clichouse的数量
           }
       },
       "column_info": {
           "table_name_1": [
               {
                   "columnName": "列名称1",
                   "type":"double"
               }, {
                   "columnName": "列名称1",
                   "type":"double"
               }],
           "table_name_2": [
               {
                   "columnName": "列名称2",
                   "type":"double"
               }, {
                   "columnName": "列名称2",
                   "type":"double"
           }]
       },
       "return_code_stdout_stderr": "标准日志和异常打印",
       "df1_table_name": "table_name_1",
       "df2_table_name": "table_name_2",
       "df1_data_frame_name": "xxxxx",
       "df2_data_frame_name": "xxxxx",
       "m1": "xxxx",
       "m2": "xxxx",
       "props"：{
             "key1": "value1",
             "key2": "value2",
        }
       }
   }
 ``` 
+ 9.同步输出组件：推送mq结构
```
{
   "project_id": 1,
   "flow_id": 100,
   "flow_instance_id": 1,
   "node_id": 11,
   "node_instance_id": 1,
   "parent_node_instance_id": -1,
   "flow_event_loop_type': 1,
   "status" : 0 // 0=执行正常，非0就是异常
   "message": "异常原因",
   "warning": "告警内容",
   "spend": 10, //算法耗时
   "result": {
       //算法运行结果放置此处, 如果开始缓存写入clickhouse, 把collection写入table_info结构里面
        "table_info" : { },
        "column_info": { },
        "std_out": "dataframe的json字符串",
        "props"： {
             "key1": "value1",
             "key2": "value2",
        }
   }
}
```
+ 10.到下一个节点，入参：
```
   {
     "project_id": 1,
     "flow_id": 100,
     "flow_instance_id": 1,
     "node_id": 11,
     "node_instance_id": 1,
     "parent_node_instance_id": -1,
     "flow_event_loop_type': 1,
     "flow_type”: "FULL",
     "tenant_id": 1,
     "app_id": 1,
     "param_data": {
         "key1": val1  			//前端页面配置参数（对应的key 含义，具体节点具体说明）
         "key2": "val2"
     },
     "previous_data": {
         //上一个节点输出参数参数，全部填充到 previous_data （第2点的result填充至此）
        "table_name" : "xx_table_name"  //训练table名称 或者 测试的表名称，依赖是训练还是测试流程",
        "data_frame_name" : "xx_data_frame_name"  //训练data_frame_name名称 或者 测试的data_frame_name，依赖是训练还是测试流程"
        "key1": "xxxx"
        "keyn": "xxxx"
     }
   }
```

+ 11. 条件判断， 推送mq结构( 针对R 断点输出的结构)：

```

{
   "project_id": 1,
   "flow_id": 100,
   "flow_instance_id": 1,
   "node_id": 11,
   "node_instance_id": 1,
   "parent_node_instance_id": -1,
   "flow_event_loop_type': 1,
   "status" : 0 // 0=执行正常，非0就是异常
   "message": "异常原因",
   "warning": "告警内容",
   "spend": 10, //算法耗时
   "result": {
      "table_info" : { },
      "column_info": { },
      "r":  true  // 输出r标记，true或者false,
      "props"： {
             "key1": "value1",
             "key2": "value2",
        }
   }
}

```
+ 12.条件判断，和专家知识不同的是，该类组件可以控制流程分支，推送mq结构（针对 routes输出结构） 

```

{
   "project_id": 1,
   "flow_id": 100,
   "flow_instance_id": 1,
   "node_id": 11,
   "node_instance_id": 1,
   "parent_node_instance_id": -1,
   "flow_event_loop_type': 1,
   "status" : 0 // 0=执行正常，非0就是异常
   "message": "异常原因",
   "warning": "告警内容",
   "spend": 10, //算法耗时
   "result": {
      "table_info" : { },
      "column_info": { },
      "routes":  {
            "df1": true,   //流程控制，DF1端口可以执行
            "df2": false,  //流程控制，DF2端口不可以执行
            "df3": true,
            ....
            "dfN": false
      },
      "props"： {
             "key1": "value1",
             "key2": "value2",
        }
   }
}

```

+ 13.循环开始(次数循环、条件循环、分组循环，分块循环)，该类组件可以控制流程分支，推送mq结构（针对 loop输出结构）

```
{
   "project_id": 1,
   "flow_id": 100,
   "flow_instance_id": 1,
   "node_id": 11,
   "node_instance_id": 1,
   "parent_node_instance_id": -1,
   "flow_event_loop_type': 1,
   "status" : 0 // 0=执行正常，非0就是异常
   "message": "异常原因",
   "warning": "告警内容",
   "spend": 10, //算法耗时
   "result": {
      "table_info" : { },
      "column_info": { },
      "loop":  true, //流程控制，DF端口可以执行后续算法，返回false不可以执行后续操作
      "props"： {
             "_loopRounds_" : 3,  //针对循环才生产一个循环次数的流程参数
             "key1": "value1",
             "key2": "value2",
      }
   }
}

```

+ 14.算法额外默认约定的规则：
 - 算法输出的表会将collection 最大行写入redis, 规则： dataset:clickhouse:maxid:%s
 - 算法输出的表会将collection 的列写入redis, 规则： dataset:clickhouse:columns:%s
 - 算法输出的任务拆分记录、算法节点执行结果保存到clickhouse表： backend_async_result
---

+ 15.列类型：
```
spark sql 类型：datatype_map = 
    {
    "string": "文本型(Str)",
    "date": "日期时间(Date)",
    "timestamp": "日期时间(Timestamp)",
    "boolean": "数值(Bool)",
    "double": "数值型(Double)",
    "float": "数值型(Float)",
    "int": "数值型(Int)",
    "bigint": "数值型(Long)",
    }
```

+ 16.应用id， 流程发布为应用之后，通过应用中心调用批处理，流处理，同步处理相关的流程
 1. 调用的时候携带应用id(id > 0)
 2. 调用同步应用的时候，使用独立的sparkSession

+ 17.python执行spark job任务id规则如下
 - tenantId_projectId_flowId_-1_flowInstanceId (建模流程)
 - tenantId_projectId_flowId_appId_flowInstanceId (批处理，流处理)
 - tenantId_projectId_flowId_appid_0(同步是共享的sparkSession, 所以流程实例为0)
