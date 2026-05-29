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
