-- MySQL dump 10.13  Distrib 9.6.0, for macos26.3 (arm64)
--
-- Host: 127.0.0.1    Database: hrrms
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `interview`
--

DROP TABLE IF EXISTS `interview`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `interview` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '面试记录ID',
  `resume_id` bigint NOT NULL COMMENT '简历ID （从简历表查找后显示应聘者姓名）（存储时存储的是简历的ID）',
  `position_id` bigint NOT NULL COMMENT '岗位ID（从岗位表查找后显示岗位名）（存储时存储的是岗位的ID）',
  `interviewer_id` bigint NOT NULL COMMENT 'HR_ID',
  `interview_time` datetime NOT NULL COMMENT '面试时间',
  `interview_location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '面试地点',
  `interview_status` tinyint NOT NULL DEFAULT '0' COMMENT '面试状态：0-待面试，1-已面试',
  `comments` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '面试评价',
  `interview_result` tinyint DEFAULT NULL COMMENT '面试结果：NULL-未评定，0-不通过，1-通过',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_resume_id` (`resume_id`) USING BTREE,
  KEY `idx_position_id` (`position_id`) USING BTREE,
  KEY `idx_interviewer_id` (`interviewer_id`) USING BTREE,
  KEY `idx_interview_status` (`interview_status`) USING BTREE,
  KEY `idx_interview_result` (`interview_result`) USING BTREE,
  KEY `idx_interview_time` (`interview_time`) USING BTREE,
  KEY `idx_interview_resume_position` (`resume_id`,`position_id`) USING BTREE,
  CONSTRAINT `chk_interview_status` CHECK (`interview_status` IN (0,1)),
  CONSTRAINT `chk_interview_result` CHECK (`interview_result` IS NULL OR `interview_result` IN (0,1)),
  CONSTRAINT `chk_interview_status_result` CHECK ((`interview_status` = 0 AND `interview_result` IS NULL) OR (`interview_status` = 1 AND `interview_result` IN (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='面试表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `interview`
--

LOCK TABLES `interview` WRITE;
/*!40000 ALTER TABLE `interview` DISABLE KEYS */;
INSERT INTO `interview` VALUES (1,1,1,1,'2025-07-05 02:00:00','北京市海淀区科技园区A座1001室',1,'技能不符合要求',1,'2025-07-01 21:46:32','2025-07-04 09:45:10'),(2,2,2,2,'2025-07-05 14:00:00','北京市海淀区科技园区A座1001室',1,'前端技术扎实，对新技术有很好的理解，UI实现能力强。',1,'2025-07-01 21:46:32','2025-07-03 09:08:41'),(32,3,3,4,'2025-07-07 01:40:41','9号楼211会议室',1,'qewwww',1,'2025-07-04 09:49:53','2025-07-08 09:49:12'),(36,42,11,2,'2025-07-17 00:00:00','撒',1,'的小案子',1,'2025-07-08 20:41:43','2025-07-08 20:42:00');
/*!40000 ALTER TABLE `interview` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `job`
--

DROP TABLE IF EXISTS `job`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `job_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位名称',
  `department_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '部门名称',
  `job_responsibilities` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位职责',
  `job_requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '岗位要求',
  `work_location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工作地点',
  `salary_min` decimal(10,0) DEFAULT NULL COMMENT '最低薪资',
  `salary_max` decimal(10,0) DEFAULT NULL COMMENT '最高薪资',
  `recruitment_count` int NOT NULL DEFAULT '1' COMMENT '招聘人数',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '发布状态（1:草稿 2:已发布 3:已关闭）',
  `recruiter_id` bigint NOT NULL COMMENT '负责人ID（需要从用户表查）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_job_title` (`job_title`) USING BTREE,
  KEY `idx_department` (`department_name`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE,
  KEY `idx_recruiter_id` (`recruiter_id`) USING BTREE,
  KEY `idx_work_location` (`work_location`) USING BTREE,
  CONSTRAINT `chk_job_status` CHECK (`status` IN (1,2,3)),
  CONSTRAINT `chk_job_recruitment_count` CHECK (`recruitment_count` > 0),
  CONSTRAINT `chk_job_salary_range` CHECK ((`salary_min` IS NULL OR `salary_min` >= 0) AND (`salary_max` IS NULL OR `salary_max` >= 0) AND (`salary_min` IS NULL OR `salary_max` IS NULL OR `salary_min` <= `salary_max`))
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='岗位表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job`
--

LOCK TABLES `job` WRITE;
/*!40000 ALTER TABLE `job` DISABLE KEYS */;
INSERT INTO `job` VALUES (1,'Java高级开发工程师','技术部','1. 负责公司核心业务系统的设计和开发\n2. 参与技术方案的讨论和制定\n3. 解决系统运行中的技术难题\n4. 指导初级工程师的开发工作','1. 计算机相关专业本科及以上学历\n2. 5年以上Java开发经验\n3. 精通Spring Boot、Spring Cloud等框架\n4. 熟悉分布式系统设计和开发','北京市海淀区',25000,35000,2,2,2,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(2,'前端开发工程师','技术部','1. 负责公司产品的前端页面开发\n2. 与后端工程师协作，完成产品功能开发\n3. 优化前端性能，提升用户体验','1. 计算机相关专业本科及以上学历\n2. 3年以上前端开发经验\n3. 精通HTML、CSS、JavaScript\n4. 熟练使用Vue、React等前端框架','北京市海淀区',18000,25000,3,2,2,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(3,'产品经理','产品部','1. 负责公司产品的规划和设计\n2. 撰写产品需求文档\n3. 跟踪产品开发进度\n4. 收集用户反馈，持续优化产品','1. 本科及以上学历\n2. 3年以上产品经理经验\n3. 良好的沟通能力和团队协作能力\n4. 对用户体验有深入理解','北京市朝阳区',20000,30000,1,2,3,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(4,'UI设计师','设计部','1. 负责公司产品的UI设计\n2. 参与产品视觉规范制定\n3. 与产品经理和开发团队协作','1. 设计相关专业本科及以上学历\n2. 2年以上UI设计经验\n3. 精通Photoshop、Sketch等设计工具\n4. 有良好的审美能力和创意思维','北京市朝阳区',15000,22000,2,2,3,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(5,'测试工程师','测试部','1. 负责公司产品的功能测试和性能测试\n2. 编写测试用例和测试报告\n3. 跟踪bug修复进度','1. 计算机相关专业本科及以上学历\n2. 2年以上软件测试经验\n3. 熟悉测试流程和测试方法\n4. 具备基本的编程能力','北京市海淀区',12000,18000,3,2,4,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(6,'运维工程师','运维部','1. 负责公司服务器和网络设备的运维\n2. 保障系统的稳定运行\n3. 处理系统故障和安全事件','1. 计算机相关专业本科及以上学历\n2. 3年以上运维经验\n3. 熟悉Linux系统和常用服务\n4. 具备网络和安全知识','北京市海淀区',15000,22000,2,2,4,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(7,'数据分析师','数据部','1. 负责公司业务数据的分析和挖掘\n2. 建立数据分析模型\n3. 撰写数据分析报告','1. 统计学或计算机相关专业本科及以上学历\n2. 2年以上数据分析经验\n3. 精通SQL，熟悉Python或R\n4. 具备数据可视化能力','上海市浦东区',18000,28000,1,2,2,'2025-07-01 21:39:33','2025-07-04 09:35:57'),(8,'人力资源专员','人力资源部','1. 负责公司招聘工作\n2. 组织员工培训和活动\n3. 处理员工入职离职手续','1. 人力资源相关专业本科及以上学历\n2. 1年以上人力资源工作经验\n3. 熟悉劳动法规和人力资源管理流程\n4. 良好的沟通能力和组织能力','上海市浦东区',8000,12000,2,2,3,'2025-07-01 21:39:33','2025-07-04 09:35:53'),(9,'市场营销专员','市场部','1. 负责公司产品的市场推广\n2. 策划营销活动\n3. 分析市场数据，提出营销建议','1. 市场营销相关专业本科及以上学历\n2. 1年以上市场营销经验\n3. 具备良好的创意思维和执行力\n4. 熟悉各种营销渠道和工具','广州市天河区',10000,15000,3,2,4,'2025-07-01 21:39:33','2025-07-03 11:30:45'),(10,'财务会计','财务部','1. 负责公司日常财务核算\n2. 编制财务报表\n3. 处理税务相关事务','1. 会计相关专业本科及以上学历\n2. 持有会计证书\n3. 2年以上财务工作经验\n4. 熟悉财税法规和会计准则','广州市天河区',12000,18000,1,2,3,'2025-07-01 21:39:33','2025-07-01 21:39:33'),(11,'Java开发工程师','技术部','负责后端系统开发，参与需求分析和系统设计','3年以上Java开发经验，熟悉Spring框架','北京市朝阳区',15000,25000,3,2,1,'2025-07-02 11:00:43','2025-07-04 09:36:40'),(16,'算法工程师','算法部','负责公司算法模型的设计、研发和优化工作，解决实际业务中的算法问题；参与业务需求分析，将业务问题转化为算法问题并提出解决方案；进行数据预处理和特征工程，为算法模型提供高质量的数据输入；评估算法模型的效果，不断迭代优化，提高模型的准确性和效率；与开发团队协作，将算法模型部署到生产环境并进行维护。','硕士及以上学历，计算机、数学、统计学等相关专业，3 年以上算法工程师经验；熟练掌握机器学习、深度学习等相关算法和框架，如 TensorFlow、PyTorch 等；具备扎实的数学基础和编程能力，熟悉 Python 或 C++ 编程语言；有实际的算法项目落地经验，在自然语言处理、计算机视觉等领域有深入研究者优先；具备良好的创新能力和团队合作精神，对算法研究有浓厚的兴趣。','北京朝阳区',30000,40000,1,3,1,'2025-07-04 09:40:16','2025-07-08 14:21:57'),(17,'大数据算法工程师','算法部','阿松大','撒旦','北京朝阳区',10000,20000,2,1,1,'2025-07-08 18:36:37','2025-07-08 18:36:37');
/*!40000 ALTER TABLE `job` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `offer`
--

DROP TABLE IF EXISTS `offer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `offer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '录用记录ID',
  `offer_id` bigint NOT NULL COMMENT '面试ID(根据此ID从面试表获取简历ID，根据获取的简历ID从简历表中获取应聘者的姓名和应聘者的电话)',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '身份证号码',
  `salary` decimal(10,0) NOT NULL COMMENT '录用薪资',
  `start_date` date NOT NULL COMMENT '入职日期',
  `offer_status` tinyint NOT NULL DEFAULT '0' COMMENT '录用状态：0-待确认，1-已接受，2-已拒绝',
  `contract_signed` tinyint NOT NULL DEFAULT '0' COMMENT '合同签署：0-未签署，1-已签署',
  `documents_submitted` tinyint NOT NULL DEFAULT '0' COMMENT '入职材料提交：0-未提交，1-已提交',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_offer_interview` (`offer_id`) USING BTREE,
  KEY `idx_offer_status` (`offer_status`) USING BTREE,
  KEY `idx_contract_signed` (`contract_signed`) USING BTREE,
  KEY `idx_documents_submitted` (`documents_submitted`) USING BTREE,
  KEY `idx_start_date` (`start_date`) USING BTREE,
  CONSTRAINT `chk_offer_status` CHECK (`offer_status` IN (0,1,2)),
  CONSTRAINT `chk_offer_contract_signed` CHECK (`contract_signed` IN (0,1)),
  CONSTRAINT `chk_offer_documents_submitted` CHECK (`documents_submitted` IN (0,1)),
  CONSTRAINT `chk_offer_post_acceptance_steps` CHECK (`offer_status` = 1 OR (`contract_signed` = 0 AND `documents_submitted` = 0)),
  CONSTRAINT `chk_offer_salary` CHECK (`salary` > 0)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='录用表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `offer`
--

LOCK TABLES `offer` WRITE;
/*!40000 ALTER TABLE `offer` DISABLE KEYS */;
INSERT INTO `offer` VALUES (2,2,'999999199001011231',22000,'2025-08-01',2,0,0,'2025-07-01 21:46:47','2025-07-01 21:46:47'),(7,1,'999999199002022342',32000,'2025-09-15',1,1,0,'2025-07-01 21:46:53','2025-07-04 09:47:25'),(15,32,'999999199503153453',25000,'2025-07-07',0,0,0,'2025-07-04 10:13:43','2025-07-04 10:13:43'),(17,36,'999999200004044564',2000,'2025-07-10',0,0,0,'2025-07-08 20:42:47','2025-07-08 20:42:47');
/*!40000 ALTER TABLE `offer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `resume`
--

DROP TABLE IF EXISTS `resume`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `resume` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '简历ID',
  `candidate_id` bigint DEFAULT NULL COMMENT '应聘者ID',
  `job_id` bigint DEFAULT NULL COMMENT '申请的岗位ID',
  `candidate_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '应聘者姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '应聘者联系电话',
  `education_background` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '教育背景',
  `work_experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '工作经验',
  `skills` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '技能描述',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '简历文件路径',
  `original_filename` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '原始文件名',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件类型',
  `is_parsed` tinyint DEFAULT '0' COMMENT '是否已解析',
  `parse_status` tinyint DEFAULT '0' COMMENT '解析状态：0-未解析，1-解析中，2-解析成功，3-解析失败',
  `file_sha256` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件 SHA-256 哈希，用于去重与解析复用',
  `structured_json` json DEFAULT NULL COMMENT '强类型结构化解析结果 JSON',
  `highest_degree` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '最高学历（如 BACHELOR/MASTER/PHD/ASSOCIATE/OTHER）',
  `years_of_experience` decimal(4,1) DEFAULT NULL COMMENT '估算工作年限',
  `normalized_skills` json DEFAULT NULL COMMENT '归一化去重后的技能标签 JSON 数组',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_candidate_name` (`candidate_name`) USING BTREE,
  KEY `idx_phone` (`phone`) USING BTREE,
  KEY `idx_parse_status` (`parse_status`) USING BTREE,
  KEY `idx_candidate_id` (`candidate_id`) USING BTREE,
  KEY `idx_job_id` (`job_id`) USING BTREE,
  KEY `idx_resume_file_sha256` (`file_sha256`) USING BTREE,
  UNIQUE KEY `uk_resume_candidate_job` (`candidate_id`,`job_id`) USING BTREE,
  UNIQUE KEY `uk_resume_id_candidate_job` (`id`,`candidate_id`,`job_id`) USING BTREE,
  CONSTRAINT `chk_resume_is_parsed` CHECK (`is_parsed` IN (0,1)),
  CONSTRAINT `chk_resume_parse_status` CHECK (`parse_status` IN (0,1,2,3)),
  CONSTRAINT `chk_resume_file_size` CHECK (`file_size` IS NULL OR `file_size` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=48 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='简历表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `resume`
--

LOCK TABLES `resume` WRITE;
/*!40000 ALTER TABLE `resume` DISABLE KEYS */;
INSERT INTO `resume` (`id`,`candidate_id`,`job_id`,`candidate_name`,`phone`,`education_background`,`work_experience`,`skills`,`file_path`,`original_filename`,`file_size`,`file_type`,`is_parsed`,`parse_status`,`create_time`,`update_time`) VALUES (1,5,1,'张三','13800000000','示例理工大学 计算机科学与技术 本科 计算机科学与技术学院 2022年09月 - 2026年06月 示例市 智育成绩专业前5% 主修课程：程序设计基础、计算机组成原理、数据结构、机器学习、深度学习、计算机视觉、云计算','示例智能科技有限公司 实习生 ai研发 2024年06月 - 2024年08月 示例市 参与日均百万级咨询量的电商客服系统升级，解决传统规则引擎泛化能力差的问题。负责多任务语义理解模块开发（意图分类/实体抽取/情感分析），要求响应速度<200ms且准确率>90%基于PyTorch重构BERT-BiLSTM-CRF混合模型，设计动态Attention Mask机制提升长文本处理能力。','Word，Excel，PowerPoint，Visio，Axure，交互设计，python，java','r2://hrrms/resumes/2026/06/85cab43e3e734332baf5a32decd2f8e7.pdf','candidate_resume.pdf',798801,'application/pdf',1,2,'2025-07-03 15:55:26','2025-07-04 10:08:21'),(2,6,2,'李四','13800000000','2022.09-至今    示例理工大学    计算机科学与技术专业（本科）','2024.07-2024.08         示例数据科技有限公司','熟练掌握 C/C++、Java、Python 等主流编程语言，具备良好的编码规范意识和重构能力；熟悉前后端技术栈（Vue.js、Spring Boot、Node.js），能独立完成完整的 Web应用从需求到部署的全生命周期；自学能力强，热衷新技术研究，如深度学习框架（PyTorch、TensorFlow）及微服务架构，不断提升专业深度和广度。','r2://hrrms/resumes/2026/06/d44b751bdd674198990d8f36a2f4e23f.pdf','resume2.pdf',360732,'application/pdf',1,2,'2025-07-03 15:57:39','2025-07-04 10:08:25'),(3,7,3,'王五','13800000000','示例理工大学 计算机科学与技术 2022.9-至今','','深度学习，机器学习，计算机视觉，java，python，c++，数据结构，计算机组成原理，计算机网络，操作系统，离散数学，计算机硬件基础。熟练使用计算机专业的各类主流语言，如：c，c++，java，python，css。熟练使用各种开发框架，如：springboot，ssm。熟练使用各种大数据框架，如：hadoop、hive、Flink 等。熟练使用各种深度学习，机器学习框架模型，如：Resnet、Transformer、VGG、SVM 等。','r2://hrrms/resumes/2026/06/4c74c252653544e8b5e524712aacc683.pdf','resume3.pdf',467983,'application/pdf',1,2,'2025-07-03 16:00:07','2025-07-04 10:08:27'),(4,9,4,'孙七','13800000000','2013.09-2017.06 示例师范大学 国际经济与贸易 硕士\n2009.09-2013.06 示例科技大学 对外汉语 学士','2015.03-2017.06 示例师范大学经济管理学院学生会 副部长\n2013.02-2014.06 示例外语培训学校 英语口语教师\n2011.06-2012.12 示例科技大学组织部 宣传干事\n2009.09-2011.02 示例科技大学网络宣传部 部长','全国计算机等级二级证书\n英语四级证书\n普通话水平测试二级甲等\nAdobe 认证设计师资格证书\n机动车驾驶证\n全国信息技术应用培训教育工程职业技能证书（AutoCAD 建筑设计）','r2://hrrms/resumes/2026/06/51ff5b8062c849c88e72e05a62a8d2f9.pdf','resume5.pdf',280285,'application/pdf',1,2,'2025-07-03 16:02:46','2025-07-04 10:08:28'),(42,19,11,'陈小红','13800000000','2009.09~2013.07 示例社会大学 计算机科学与技术 本科','2016.07~2018.08 示例信息科技有限公司 Java 工程师\n2015.07~2016.06 示例网络技术有限公司 Java 工程师\n2013.07~2015.06 示例软件开发有限公司 Java 工程师','5 年 JAVA 开发经验，负责过小微平台的后台交互设计开发，有丰富的项目开发设计经验。熟悉主流开发框架 SpringMVC、Struts2、Hibernate、MyBatis。熟悉 MyEclipse、Intellij IDEA、Postman、TeamViewer、SVN\\Maven 版本管理及构建工具等，了解 Git 使用。了解微信开发文档，有较强的逻辑思维、业务理解充分和设计能力、代码规范习惯。了解 Linux 系统及常用命令，了解 Redis 缓存和 SpringBoot 并在持续学习中。',NULL,NULL,NULL,NULL,1,2,'2025-07-08 09:16:35','2025-07-08 09:22:23');
/*!40000 ALTER TABLE `resume` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `job_application`
--

DROP TABLE IF EXISTS `job_application`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_application` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `candidate_id` bigint NOT NULL COMMENT '候选人ID',
  `job_id` bigint NOT NULL COMMENT '岗位ID',
  `resume_id` bigint DEFAULT NULL COMMENT '绑定的简历ID',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'applied' COMMENT '申请状态',
  `apply_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_job_application_candidate_job` (`candidate_id`,`job_id`) USING BTREE,
  UNIQUE KEY `uk_job_application_resume_job` (`resume_id`,`job_id`) USING BTREE,
  KEY `idx_job_application_candidate_id` (`candidate_id`) USING BTREE,
  KEY `idx_job_application_job_id` (`job_id`) USING BTREE,
  KEY `idx_job_application_resume_id` (`resume_id`) USING BTREE,
  KEY `idx_job_application_resume_candidate_job` (`resume_id`,`candidate_id`,`job_id`) USING BTREE,
  KEY `idx_job_application_status` (`status`) USING BTREE,
  KEY `idx_job_application_apply_time` (`apply_time`) USING BTREE,
  CONSTRAINT `chk_job_application_status` CHECK (`status` IN ('applied','pending_resume','interview_pending','interviewed','interviewed_access','interviewed_rejected','hired','rejected','accepted','declined'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='岗位申请表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Migrating data for table `job_application`
--

INSERT INTO `job_application` (`id`,`candidate_id`,`job_id`,`resume_id`,`status`,`apply_time`,`create_time`,`update_time`)
SELECT
  `r`.`id`,
  `r`.`candidate_id`,
  `r`.`job_id`,
  `r`.`id`,
  'applied',
  `r`.`create_time`,
  `r`.`create_time`,
  COALESCE(`r`.`update_time`, `r`.`create_time`)
FROM `resume` `r`
WHERE `r`.`candidate_id` IS NOT NULL
  AND `r`.`job_id` IS NOT NULL
ON DUPLICATE KEY UPDATE
  `resume_id` = VALUES(`resume_id`),
  `update_time` = GREATEST(`job_application`.`update_time`, VALUES(`update_time`));

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名，唯一',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '真实姓名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱，唯一',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `avatar_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像URL',
  `user_type` tinyint NOT NULL DEFAULT '1' COMMENT '用户类型：0-HR管理员，1-应聘者',
  `token_version` int NOT NULL DEFAULT '0' COMMENT '登录令牌版本',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_username` (`username`) USING BTREE,
  UNIQUE KEY `uk_email` (`email`) USING BTREE,
  KEY `idx_user_type` (`user_type`) USING BTREE,
  KEY `idx_phone` (`phone`) USING BTREE,
  CONSTRAINT `chk_user_type` CHECK (`user_type` IN (0,1)),
  CONSTRAINT `chk_user_token_version` CHECK (`token_version` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` (`id`,`username`,`password`,`name`,`email`,`phone`,`avatar_url`,`user_type`,`create_time`,`update_time`) VALUES (1,'admin','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','系统管理员','admin@example.com','13800000000','',0,'2025-07-01 21:39:33','2025-07-03 15:49:40'),(2,'hr01','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','HR示例','hr01@example.com','13800000000',NULL,0,'2025-07-01 21:39:33','2025-07-03 15:49:46'),(3,'hr02','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','HR示例','hr02@example.com','13800000000',NULL,0,'2025-07-01 21:39:33','2025-07-03 15:49:46'),(4,'hr03','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','HR示例','hr03@example.com','13800000000',NULL,0,'2025-07-01 21:39:33','2025-07-03 15:49:46'),(5,'can01','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','张三','can01@example.com','13800000000',NULL,1,'2025-07-01 21:39:33','2025-07-03 15:49:46'),(6,'can02','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','李四','can02@example.com','13800000000',NULL,1,'2025-07-01 21:39:33','2025-07-03 15:52:08'),(7,'can03','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','王五','can03@example.com','13800000000',NULL,1,'2025-07-03 15:59:40','2025-07-03 15:59:52'),(8,'can04','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','赵六','can04@example.com','13800000000',NULL,1,'2025-07-03 16:00:39','2025-07-03 16:01:05'),(9,'can05','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','孙七','can05@example.com','13800000000',NULL,1,'2025-07-03 16:02:23','2025-07-03 16:02:28'),(10,'can06','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','周八','can06@example.com','13800000000',NULL,1,'2025-07-03 16:07:12','2025-07-03 16:30:48'),(11,'can07','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','吴九','can07@example.com','13800000000',NULL,1,'2025-07-03 16:12:36','2025-07-03 16:30:50'),(12,'can08','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','郑十','can08@example.com','13800000000',NULL,1,'2025-07-03 16:14:31','2025-07-03 16:30:53'),(18,'can09','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','冯小明','can09@example.com','13800000000',NULL,1,'2025-07-03 16:25:03','2025-07-03 16:25:03'),(19,'can10','pbkdf2$120000$oil4q3b8vh2c3rMqqIBrCQ==$UUGrLORuP8/MQMHC0oh0BlY9u2cjJyuZMzGg4IFpgw0=','陈小红','can10@example.com','13800000000',NULL,1,'2025-07-03 16:35:46','2025-07-03 16:35:46');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Foreign key constraints for core recruitment relations
--

/*!40014 SET FOREIGN_KEY_CHECKS=1 */;
/*!40014 SET UNIQUE_CHECKS=1 */;

ALTER TABLE `job`
  ADD CONSTRAINT `fk_job_recruiter_user`
  FOREIGN KEY (`recruiter_id`) REFERENCES `user` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `resume`
  ADD CONSTRAINT `fk_resume_candidate_user`
  FOREIGN KEY (`candidate_id`) REFERENCES `user` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_resume_job`
  FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `job_application`
  ADD CONSTRAINT `fk_job_application_candidate_user`
  FOREIGN KEY (`candidate_id`) REFERENCES `user` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_job_application_job`
  FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_job_application_resume_candidate_job`
  FOREIGN KEY (`resume_id`, `candidate_id`, `job_id`)
  REFERENCES `resume` (`id`, `candidate_id`, `job_id`)
  ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `interview`
  ADD CONSTRAINT `fk_interview_resume`
  FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_interview_position_job`
  FOREIGN KEY (`position_id`) REFERENCES `job` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_interview_interviewer_user`
  FOREIGN KEY (`interviewer_id`) REFERENCES `user` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_interview_application_resume_job`
  FOREIGN KEY (`resume_id`, `position_id`)
  REFERENCES `job_application` (`resume_id`, `job_id`)
  ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `offer`
  ADD CONSTRAINT `fk_offer_interview`
  FOREIGN KEY (`offer_id`) REFERENCES `interview` (`id`)
  ON DELETE RESTRICT ON UPDATE CASCADE;

--
-- Temporary view structure for view `v_application_detail`
--

DROP TABLE IF EXISTS `v_application_detail`;
/*!50001 DROP VIEW IF EXISTS `v_application_detail`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_application_detail` AS SELECT 
 1 AS `id`,
 1 AS `candidate_id`,
 1 AS `candidate_name`,
 1 AS `job_id`,
 1 AS `job_title`,
 1 AS `department_name`,
 1 AS `work_location`,
 1 AS `status`,
 1 AS `status_display`,
 1 AS `apply_time`,
 1 AS `interview_time`,
 1 AS `start_date`,
 1 AS `resume_id`,
 1 AS `interview_id`,
 1 AS `offer_id`,
 1 AS `resume_candidate_name`,
 1 AS `candidate_phone`,
 1 AS `education_background`,
 1 AS `work_experience`,
 1 AS `skills`,
 1 AS `interview_location`,
 1 AS `interviewer`,
 1 AS `comments`,
 1 AS `interview_result`,
 1 AS `salary`,
 1 AS `offer_status`,
 1 AS `contract_signed`,
 1 AS `documents_submitted`,
 1 AS `create_time`,
 1 AS `update_time`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping events for database 'hrrms'
--

--
-- Dumping routines for database 'hrrms'
--
/*!50003 DROP PROCEDURE IF EXISTS `get_application_statistics` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `get_application_statistics`()
BEGIN
    SELECT '=== 申请状态统计报告 ===' as report_title;

    -- 1. 总体状态分布
    SELECT
        '申请状态分布' as report_type,
        status,
        status_display,
        COUNT(*) as count,
        ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM v_application_detail), 2) as percentage
    FROM v_application_detail
    GROUP BY status, status_display
    ORDER BY count DESC;

    -- 2. 按岗位统计申请数量
    SELECT
        '按岗位统计' as report_type,
        job_title,
        department_name,
        COUNT(*) as application_count,
        COUNT(DISTINCT candidate_id) as unique_candidates
    FROM v_application_detail
    WHERE job_title IS NOT NULL
    GROUP BY job_title, department_name
    ORDER BY application_count DESC
    LIMIT 10;

    -- 3. 按候选人统计申请数量
    SELECT
        '活跃候选人统计' as report_type,
        candidate_name,
        COUNT(*) as application_count,
        COUNT(DISTINCT job_id) as applied_jobs
    FROM v_application_detail
    GROUP BY candidate_id, candidate_name
    HAVING application_count > 1
    ORDER BY application_count DESC
    LIMIT 10;

    -- 4. 最近申请趋势（按天统计）
    SELECT
        '最近申请趋势' as report_type,
        DATE(apply_time) as apply_date,
        COUNT(*) as daily_applications
    FROM v_application_detail
    WHERE apply_time >= DATE_SUB(NOW(), INTERVAL 30 DAY)
    GROUP BY DATE(apply_time)
    ORDER BY apply_date DESC
    LIMIT 15;

    -- 5. 面试转化率统计
    SELECT
        '面试转化率' as report_type,
        '总申请数' as metric,
        COUNT(*) as value
    FROM v_application_detail

    UNION ALL

    SELECT
        '面试转化率' as report_type,
        '进入面试数' as metric,
        COUNT(*) as value
    FROM v_application_detail
    WHERE status IN ('interview_pending', 'interviewed_access', 'interviewed_rejected', 'accepted', 'declined')

    UNION ALL

    SELECT
        '面试转化率' as report_type,
        '面试通过数' as metric,
        COUNT(*) as value
    FROM v_application_detail
    WHERE status IN ('interviewed_access', 'accepted', 'declined')

    UNION ALL

    SELECT
        '面试转化率' as report_type,
        '最终录用数' as metric,
        COUNT(*) as value
    FROM v_application_detail
    WHERE status = 'accepted';

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `get_candidate_applications` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `get_candidate_applications`(IN p_candidate_id BIGINT,
    IN p_job_title VARCHAR(100),
    IN p_status VARCHAR(20),
    IN p_page_num INT,
    IN p_page_size INT)
BEGIN
    DECLARE v_offset INT DEFAULT 0;

    SET v_offset = (p_page_num - 1) * p_page_size;

    -- 鏌ヨ?鐢宠?鍒楄〃
    SELECT
        id,
        candidate_id,
        candidate_name,
        job_id,
        job_title,
        department_name,
        work_location,
        status,
        status_display,
        apply_time,
        interview_time,
        interview_location,
        interviewer,
        comments,
        salary,
        start_date,
        offer_status,
        resume_id,
        interview_id,
        offer_id,
        create_time,
        update_time
    FROM v_application_detail
    WHERE candidate_id = p_candidate_id
      AND (p_job_title IS NULL OR job_title LIKE CONCAT('%', p_job_title, '%'))
      AND (p_status IS NULL OR status = p_status)
    ORDER BY update_time DESC
    LIMIT p_page_size OFFSET v_offset;

    -- 鏌ヨ?鎬绘暟
    SELECT COUNT(*) as total
    FROM v_application_detail
    WHERE candidate_id = p_candidate_id
      AND (p_job_title IS NULL OR job_title LIKE CONCAT('%', p_job_title, '%'))
      AND (p_status IS NULL OR status = p_status);

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Final view structure for view `v_application_detail`
--

/*!50001 DROP VIEW IF EXISTS `v_application_detail`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_application_detail` AS select concat('A',`ja`.`id`) AS `id`,`ja`.`candidate_id` AS `candidate_id`,coalesce(`u`.`name`,`r`.`candidate_name`) AS `candidate_name`,`ja`.`job_id` AS `job_id`,coalesce(`j`.`job_title`,'申请职位') AS `job_title`,coalesce(`j`.`department_name`,'待确认') AS `department_name`,coalesce(`j`.`work_location`,'待确认') AS `work_location`,(case when (`o`.`offer_status` = 1) then 'accepted' when (`o`.`offer_status` = 2) then 'declined' when ((`i`.`interview_status` = 1) and (`i`.`interview_result` = 1)) then 'interviewed_access' when ((`i`.`interview_status` = 1) and (`i`.`interview_result` = 0)) then 'interviewed_rejected' when ((`i`.`id` is not null) and (`i`.`interview_status` = 0)) then 'interview_pending' else `ja`.`status` end) AS `status`,(case when (`o`.`offer_status` = 1) then '已接受' when (`o`.`offer_status` = 2) then '已拒绝' when ((`i`.`interview_status` = 1) and (`i`.`interview_result` = 1)) then '面试通过' when ((`i`.`interview_status` = 1) and (`i`.`interview_result` = 0)) then '面试未过' when ((`i`.`id` is not null) and (`i`.`interview_status` = 0)) then '待面试' when (`ja`.`status` = 'applied') then '已申请' else '未知' end) AS `status_display`,`ja`.`apply_time` AS `apply_time`,`i`.`interview_time` AS `interview_time`,`o`.`start_date` AS `start_date`,`ja`.`resume_id` AS `resume_id`,`i`.`id` AS `interview_id`,`o`.`id` AS `offer_id`,`r`.`candidate_name` AS `resume_candidate_name`,`r`.`phone` AS `candidate_phone`,`r`.`education_background` AS `education_background`,`r`.`work_experience` AS `work_experience`,`r`.`skills` AS `skills`,`i`.`interview_location` AS `interview_location`,`hr`.`name` AS `interviewer`,`i`.`comments` AS `comments`,`i`.`interview_result` AS `interview_result`,`o`.`salary` AS `salary`,`o`.`offer_status` AS `offer_status`,`o`.`contract_signed` AS `contract_signed`,`o`.`documents_submitted` AS `documents_submitted`,`ja`.`create_time` AS `create_time`,coalesce(`o`.`update_time`,`i`.`update_time`,`r`.`update_time`,`ja`.`update_time`) AS `update_time` from (((((`job_application` `ja` left join `resume` `r` on((`ja`.`resume_id` = `r`.`id`))) left join `user` `u` on((`ja`.`candidate_id` = `u`.`id`))) left join `job` `j` on((`ja`.`job_id` = `j`.`id`))) left join `interview` `i` on(((`ja`.`resume_id` = `i`.`resume_id`) and (`ja`.`job_id` = `i`.`position_id`)))) left join `user` `hr` on((`i`.`interviewer_id` = `hr`.`id`))) left join `offer` `o` on((`i`.`id` = `o`.`offer_id`)) where (`ja`.`candidate_id` is not null) order by coalesce(`o`.`update_time`,`i`.`update_time`,`r`.`update_time`,`ja`.`update_time`) desc */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


-- ----------------------------
-- Table structure for resume_parse_task
-- ----------------------------
DROP TABLE IF EXISTS `resume_parse_task`;
CREATE TABLE `resume_parse_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `resume_id` bigint NOT NULL COMMENT '关联简历ID',
  `file_sha256` varchar(64) DEFAULT NULL COMMENT '简历文件SHA-256',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PARSING/SUCCEEDED/FAILED/DEAD',
  `attempt_count` int NOT NULL DEFAULT '0' COMMENT '已尝试次数',
  `max_attempts` int NOT NULL DEFAULT '3' COMMENT '最大尝试次数',
  `lease_expire_at` datetime DEFAULT NULL COMMENT '执行租约过期时间，超时自动回收',
  `next_retry_at` datetime DEFAULT NULL COMMENT '下次允许执行/重试时间',
  `cache_hit` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否命中SHA-256缓存复用',
  `error_code` varchar(64) DEFAULT NULL COMMENT '错误码',
  `error_message` varchar(1000) DEFAULT NULL COMMENT '失败详情',
  `trace_id` varchar(64) NOT NULL COMMENT '全链路追踪ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_task_resume_status` (`resume_id`,`status`),
  KEY `idx_task_poll` (`status`,`next_retry_at`),
  KEY `idx_task_lease` (`status`,`lease_expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历异步解析任务表';

-- ----------------------------
-- Table structure for llm_call_log
-- ----------------------------
DROP TABLE IF EXISTS `llm_call_log`;
CREATE TABLE `llm_call_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `trace_id` varchar(64) NOT NULL COMMENT '追踪ID',
  `task_id` bigint DEFAULT NULL COMMENT '关联解析任务ID',
  `resume_id` bigint DEFAULT NULL COMMENT '关联简历ID',
  `scene` varchar(32) NOT NULL COMMENT '调用场景：RESUME_PARSE / SELF_REPAIR',
  `prompt_version` varchar(32) NOT NULL COMMENT 'Prompt版本号',
  `model` varchar(64) NOT NULL COMMENT '模型名称',
  `input_tokens` int DEFAULT NULL COMMENT '输入Token数',
  `output_tokens` int DEFAULT NULL COMMENT '输出Token数',
  `total_tokens` int DEFAULT NULL COMMENT '总Token数',
  `latency_ms` bigint NOT NULL COMMENT '单次模型调用耗时(ms)',
  `repair_attempt` int NOT NULL DEFAULT '0' COMMENT '第几次修复（0=首次抽取，1/2=自修复）',
  `success` tinyint(1) NOT NULL DEFAULT '0' COMMENT '本次调用及校验是否成功',
  `error_type` varchar(64) DEFAULT NULL COMMENT '错误类型',
  `error_message` varchar(1000) DEFAULT NULL COMMENT '错误信息',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_llm_trace` (`trace_id`),
  KEY `idx_llm_task` (`task_id`),
  KEY `idx_llm_resume` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='LLM调用可观测日志表';

-- Dump completed on 2026-06-23 18:02:49
