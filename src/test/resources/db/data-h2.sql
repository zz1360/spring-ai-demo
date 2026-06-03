insert into report_parameter_options (
    parameter_code, parameter_name, option_value, option_label,
    option_description, sort_order, default_option, enabled
) values
    ('report_granularity', '汇总粒度', 'DAILY', '按日汇总', '逐日观察指标变化，适合当前十天样例数据。', 10, true, true),
    ('report_granularity', '汇总粒度', 'WEEKLY', '按周汇总', '按自然周聚合，适合更长时间段。', 20, false, true),
    ('report_granularity', '汇总粒度', 'PERIOD', '区间汇总', '聚合整个诊断时间段，突出总体结论。', 30, false, true),
    ('analysis_focus', '分析重点', 'COMPREHENSIVE', '综合诊断', '综合考察指标表现、偏差和归因影响。', 10, true, true),
    ('analysis_focus', '分析重点', 'ANOMALY', '异常优先', '优先关注异常率与偏离基线的指标。', 20, false, true),
    ('analysis_focus', '分析重点', 'EFFICIENCY', '效率优先', '优先关注处理效率和转化表现。', 30, false, true),
    ('analysis_focus', '分析重点', 'SATISFACTION', '满意度优先', '优先关注满意度及相关影响对象。', 40, false, true),
    ('anomaly_sensitivity', '异常敏感度', 'STANDARD', '标准敏感度', '采用默认阈值识别值得关注的异常。', 10, true, true),
    ('anomaly_sensitivity', '异常敏感度', 'HIGH', '高敏感度', '更早提示轻微偏差，适合重点监控。', 20, false, true),
    ('anomaly_sensitivity', '异常敏感度', 'CONSERVATIVE', '稳健敏感度', '仅突出更明显的异常，减少噪声。', 30, false, true),
    ('report_detail_level', '报告详略', 'STANDARD', '标准报告', '生成关键发现、排名和指标明细。', 10, true, true),
    ('report_detail_level', '报告详略', 'SUMMARY', '摘要报告', '侧重结论和建议，减少明细内容。', 20, false, true),
    ('report_detail_level', '报告详略', 'FULL', '完整报告', '保留更完整的数据附录和诊断信息。', 30, false, true);

insert into diagnosis_object_options (
    object_type, object_id, object_name, sort_order, enabled
) values
    ('customer', 'C001', '客户A', 10, true),
    ('customer', 'C002', '客户B', 20, true),
    ('venue', 'V001', '一号场地', 30, true);

insert into attribution_object_type_options (
    object_type, type_name, sort_order, enabled
) values
    ('person', '人员', 10, true),
    ('aoi', 'AOI区域', 20, true);

insert into attribution_object_options (
    object_type, object_id, object_name, sort_order, enabled
) values
    ('person', 'P001', '张三', 10, true),
    ('person', 'P002', '李四', 20, true),
    ('person', 'P003', '王五', 30, true),
    ('aoi', 'A001', '入口区域', 10, true),
    ('aoi', 'A002', '收银区域', 20, true),
    ('aoi', 'A003', '货架区域', 30, true);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P001', '张三',
       dateadd('DAY', X - 1, date '2026-05-01'), '活跃度', 'HIGHER_BETTER',
       118 + X * 2, 132 + X, '次'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P001', '张三',
       dateadd('DAY', X - 1, date '2026-05-01'), '转化率', 'HIGHER_BETTER',
       0.214 + X * 0.002, 0.245, '%'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P001', '张三',
       dateadd('DAY', X - 1, date '2026-05-01'), '异常率', 'LOWER_BETTER',
       0.065 + X * 0.001, 0.052, '%'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P001', '张三',
       dateadd('DAY', X - 1, date '2026-05-01'), '满意度', 'HIGHER_BETTER',
       83 + X * 0.3, 88, '分'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P001', '张三',
       dateadd('DAY', X - 1, date '2026-05-01'), '处理效率', 'HIGHER_BETTER',
       91 + X * 0.4, 95, '分'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P002', '李四',
       dateadd('DAY', X - 1, date '2026-05-01'), '活跃度', 'HIGHER_BETTER',
       126 + X * 1.5, 130 + X, '次'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P002', '李四',
       dateadd('DAY', X - 1, date '2026-05-01'), '转化率', 'HIGHER_BETTER',
       0.238 + X * 0.001, 0.245, '%'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P002', '李四',
       dateadd('DAY', X - 1, date '2026-05-01'), '异常率', 'LOWER_BETTER',
       0.052 + X * 0.0005, 0.052, '%'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P002', '李四',
       dateadd('DAY', X - 1, date '2026-05-01'), '满意度', 'HIGHER_BETTER',
       86 + X * 0.2, 88, '分'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P002', '李四',
       dateadd('DAY', X - 1, date '2026-05-01'), '处理效率', 'HIGHER_BETTER',
       96 + X * 0.2, 95, '分'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P003', '王五',
       dateadd('DAY', X - 1, date '2026-05-01'), '活跃度', 'HIGHER_BETTER',
       98 + X, 128 + X, '次'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P003', '王五',
       dateadd('DAY', X - 1, date '2026-05-01'), '转化率', 'HIGHER_BETTER',
       0.188 + X * 0.001, 0.242, '%'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P003', '王五',
       dateadd('DAY', X - 1, date '2026-05-01'), '异常率', 'LOWER_BETTER',
       0.078 + X * 0.0012, 0.05, '%'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P003', '王五',
       dateadd('DAY', X - 1, date '2026-05-01'), '满意度', 'HIGHER_BETTER',
       78 + X * 0.25, 87, '分'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
select 'customer', 'C001', '客户A', 'person', 'P003', '王五',
       dateadd('DAY', X - 1, date '2026-05-01'), '处理效率', 'HIGHER_BETTER',
       84 + X * 0.3, 94, '分'
from system_range(1, 10);

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
with days(day_number) as (
    select X from system_range(1, 10)
),
people(object_id, object_name) as (
    select 'P001', '张三'
    union all
    select 'P002', '李四'
    union all
    select 'P003', '王五'
),
metrics(metric_name, metric_direction, unit) as (
    select '订单量', 'HIGHER_BETTER', '单'
    union all
    select '复购率', 'HIGHER_BETTER', '%'
    union all
    select '客诉率', 'LOWER_BETTER', '%'
    union all
    select '满意度', 'HIGHER_BETTER', '分'
    union all
    select '响应效率', 'HIGHER_BETTER', '分'
)
select
    'customer',
    'C002',
    '客户B',
    'person',
    people.object_id,
    people.object_name,
    dateadd('DAY', days.day_number - 1, date '2026-05-01'),
    metrics.metric_name,
    metrics.metric_direction,
    case
        when people.object_id = 'P001' and metrics.metric_name = '订单量' then 168 + days.day_number * 2
        when people.object_id = 'P001' and metrics.metric_name = '复购率' then 0.335 + days.day_number * 0.001
        when people.object_id = 'P001' and metrics.metric_name = '客诉率' then 0.031 + days.day_number * 0.0003
        when people.object_id = 'P001' and metrics.metric_name = '满意度' then 91 + days.day_number * 0.2
        when people.object_id = 'P001' and metrics.metric_name = '响应效率' then 96 + days.day_number * 0.2
        when people.object_id = 'P002' and metrics.metric_name = '订单量' then 142 + days.day_number
        when people.object_id = 'P002' and metrics.metric_name = '复购率' then 0.256 + days.day_number * 0.0006
        when people.object_id = 'P002' and metrics.metric_name = '客诉率' then 0.072 + days.day_number * 0.001
        when people.object_id = 'P002' and metrics.metric_name = '满意度' then 82 + days.day_number * 0.15
        when people.object_id = 'P002' and metrics.metric_name = '响应效率' then 86 + days.day_number * 0.25
        when people.object_id = 'P003' and metrics.metric_name = '订单量' then 132 + days.day_number * 1.2
        when people.object_id = 'P003' and metrics.metric_name = '复购率' then 0.238 + days.day_number * 0.0005
        when people.object_id = 'P003' and metrics.metric_name = '客诉率' then 0.058 + days.day_number * 0.0008
        when people.object_id = 'P003' and metrics.metric_name = '满意度' then 84 + days.day_number * 0.1
        when people.object_id = 'P003' and metrics.metric_name = '响应效率' then 88 + days.day_number * 0.2
    end,
    case
        when metrics.metric_name = '订单量' then 155 + days.day_number
        when metrics.metric_name = '复购率' then 0.31
        when metrics.metric_name = '客诉率' then 0.045
        when metrics.metric_name = '满意度' then 89
        when metrics.metric_name = '响应效率' then 94
    end,
    metrics.unit
from days
cross join people
cross join metrics;

insert into diagnosis_metrics (
    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
    attribution_object_type, attribution_object_id, attribution_object_name,
    metric_date, metric_name, metric_direction, actual_value, baseline_value, unit
)
with days(day_number) as (
    select X from system_range(1, 10)
),
areas(object_id, object_name) as (
    select 'A001', '入口区域'
    union all
    select 'A002', '收银区域'
    union all
    select 'A003', '货架区域'
),
metrics(metric_name, metric_direction, unit) as (
    select '客流量', 'HIGHER_BETTER', '人次'
    union all
    select '拥堵指数', 'LOWER_BETTER', '%'
    union all
    select '停留时长', 'LOWER_BETTER', '分钟'
    union all
    select '服务效率', 'HIGHER_BETTER', '分'
    union all
    select '设备异常率', 'LOWER_BETTER', '%'
)
select
    'venue',
    'V001',
    '一号场地',
    'aoi',
    areas.object_id,
    areas.object_name,
    dateadd('DAY', days.day_number - 1, date '2026-05-01'),
    metrics.metric_name,
    metrics.metric_direction,
    case
        when areas.object_id = 'A001' and metrics.metric_name = '客流量' then 620 + days.day_number * 8
        when areas.object_id = 'A001' and metrics.metric_name = '拥堵指数' then 0.62 + days.day_number * 0.006
        when areas.object_id = 'A001' and metrics.metric_name = '停留时长' then 11.4 + days.day_number * 0.12
        when areas.object_id = 'A001' and metrics.metric_name = '服务效率' then 83 + days.day_number * 0.2
        when areas.object_id = 'A001' and metrics.metric_name = '设备异常率' then 0.031 + days.day_number * 0.0008
        when areas.object_id = 'A002' and metrics.metric_name = '客流量' then 510 + days.day_number * 5
        when areas.object_id = 'A002' and metrics.metric_name = '拥堵指数' then 0.48 + days.day_number * 0.004
        when areas.object_id = 'A002' and metrics.metric_name = '停留时长' then 8.8 + days.day_number * 0.08
        when areas.object_id = 'A002' and metrics.metric_name = '服务效率' then 88 + days.day_number * 0.15
        when areas.object_id = 'A002' and metrics.metric_name = '设备异常率' then 0.044 + days.day_number * 0.001
        when areas.object_id = 'A003' and metrics.metric_name = '客流量' then 430 + days.day_number * 4
        when areas.object_id = 'A003' and metrics.metric_name = '拥堵指数' then 0.35 + days.day_number * 0.003
        when areas.object_id = 'A003' and metrics.metric_name = '停留时长' then 6.4 + days.day_number * 0.04
        when areas.object_id = 'A003' and metrics.metric_name = '服务效率' then 93 + days.day_number * 0.1
        when areas.object_id = 'A003' and metrics.metric_name = '设备异常率' then 0.021 + days.day_number * 0.0004
    end,
    case
        when metrics.metric_name = '客流量' then 560 + days.day_number * 4
        when metrics.metric_name = '拥堵指数' then 0.42
        when metrics.metric_name = '停留时长' then 7.2
        when metrics.metric_name = '服务效率' then 92
        when metrics.metric_name = '设备异常率' then 0.026
    end,
    metrics.unit
from days
cross join areas
cross join metrics;
