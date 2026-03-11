// ============================================================
// 代驾出行系统 MongoDB 初始化脚本
// 数据库: MongoDB 7.0
// ============================================================

use daijia_mongo;

// ============================================================
// 1. 定位轨迹集合 (location_track)
// 存储司机代驾过程中的GPS轨迹
// ============================================================
db.createCollection("location_track", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["orderId", "driverId", "points", "createTime"],
            properties: {
                orderId:    { bsonType: "long",   description: "订单ID" },
                orderNo:    { bsonType: "string", description: "订单编号" },
                driverId:   { bsonType: "long",   description: "司机ID" },
                totalDistance: { bsonType: "double", description: "总里程(km)" },
                points: {
                    bsonType: "array",
                    description: "轨迹点数组",
                    items: {
                        bsonType: "object",
                        required: ["lng", "lat", "timestamp"],
                        properties: {
                            lng:       { bsonType: "double", description: "经度" },
                            lat:       { bsonType: "double", description: "纬度" },
                            speed:     { bsonType: "double", description: "速度(km/h)" },
                            direction: { bsonType: "double", description: "方向角(0-360)" },
                            altitude:  { bsonType: "double", description: "海拔(m)" },
                            timestamp: { bsonType: "date",   description: "时间戳" }
                        }
                    }
                },
                status:     { bsonType: "int",    description: "0记录中,1已完成" },
                startTime:  { bsonType: "date",   description: "代驾开始时间" },
                endTime:    { bsonType: "date",   description: "代驾结束时间" },
                createTime: { bsonType: "date",   description: "创建时间" },
                updateTime: { bsonType: "date",   description: "更新时间" }
            }
        }
    }
});

// 定位轨迹索引
db.location_track.createIndex({ "orderId": 1 }, { unique: true });
db.location_track.createIndex({ "driverId": 1 });
db.location_track.createIndex({ "createTime": 1 }, { expireAfterSeconds: 7776000 }); // 90天TTL

// ============================================================
// 2. 监控记录集合 (monitor_record)
// 存储代驾过程录音/文本审核记录
// ============================================================
db.createCollection("monitor_record", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["orderId", "driverId", "createTime"],
            properties: {
                orderId:     { bsonType: "long",   description: "订单ID" },
                orderNo:     { bsonType: "string", description: "订单编号" },
                driverId:    { bsonType: "long",   description: "司机ID" },
                passengerId: { bsonType: "long",   description: "乘客ID" },
                recordType:  { bsonType: "int",    description: "记录类型:1录音,2文字" },
                audioUrl:    { bsonType: "string", description: "录音文件URL(MinIO)" },
                audioDuration: { bsonType: "int",  description: "录音时长(秒)" },
                textContent: { bsonType: "string", description: "语音转文字内容" },
                auditStatus: { bsonType: "int",    description: "审核状态:0待审核,1通过,2违规" },
                auditResult: { bsonType: "string", description: "审核结果" },
                riskLevel:   { bsonType: "int",    description: "风险等级:0正常,1低风险,2中风险,3高风险" },
                riskKeywords: { bsonType: "array", description: "命中风险关键词" },
                createTime:  { bsonType: "date",   description: "创建时间" },
                auditTime:   { bsonType: "date",   description: "审核时间" }
            }
        }
    }
});

// 监控记录索引
db.monitor_record.createIndex({ "orderId": 1 });
db.monitor_record.createIndex({ "driverId": 1 });
db.monitor_record.createIndex({ "auditStatus": 1 });
db.monitor_record.createIndex({ "createTime": 1 }, { expireAfterSeconds: 15552000 }); // 180天TTL

// ============================================================
// 3. 消息推送记录集合 (push_message)
// ============================================================
db.createCollection("push_message");

db.push_message.createIndex({ "userId": 1 });
db.push_message.createIndex({ "isRead": 1 });
db.push_message.createIndex({ "createTime": 1 }, { expireAfterSeconds: 2592000 }); // 30天TTL

// ============================================================
// 4. 系统配置集合 (sys_config)
// ============================================================
db.createCollection("sys_config");

db.sys_config.createIndex({ "configKey": 1 }, { unique: true });

// 插入默认配置
db.sys_config.insertMany([
    {
        configKey:   "order.dispatch.radius",
        configValue: "5000",
        description: "订单派发搜索半径(米)",
        createTime:  new Date()
    },
    {
        configKey:   "order.dispatch.timeout",
        configValue: "60",
        description: "订单接单超时时间(秒)",
        createTime:  new Date()
    },
    {
        configKey:   "driver.location.expire",
        configValue: "60",
        description: "司机位置缓存过期时间(秒)",
        createTime:  new Date()
    },
    {
        configKey:   "order.cancel.free.minute",
        configValue: "5",
        description: "免责取消订单时间(分钟)",
        createTime:  new Date()
    },
    {
        configKey:   "monitor.audit.enable",
        configValue: "true",
        description: "是否启用代驾监控审核",
        createTime:  new Date()
    }
]);

// ============================================================
// 5. 司机行程统计集合 (driver_statistics)
// ============================================================
db.createCollection("driver_statistics");

db.driver_statistics.createIndex({ "driverId": 1, "statDate": 1 }, { unique: true });
db.driver_statistics.createIndex({ "statDate": 1 });

// ============================================================
// 6. 订单变更日志集合 (order_change_log)
// ============================================================
// 记录订单状态流转历史
db.createCollection("order_change_log");

db.order_change_log.createIndex({ "orderId": 1 });
db.order_change_log.createIndex({ "createTime": 1 }, { expireAfterSeconds: 7776000 }); // 90天TTL

print("MongoDB 初始化完成!");
