# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Test case documentation for the Manager Dashboard (经理人看板) project. See parent directory `../CLAUDE.md` for build commands and architecture details.

## Test Case Registry

**File:** `经理人看板_测试用例.csv`

**CSV Columns:**
1. 测试用例ID - Test Case ID (TC-001 to TC-102)
2. 关联任务ID - Task ID (FE-xxx for frontend, BE-xxx for backend)
3. 里程碑 - Milestone (M1-M4)
4. 测试类型 - Test Type (功能/UI/接口/性能/单元/验收/部署)
5. 测试名称 - Test Name
6. 前置条件 - Preconditions
7. 测试步骤 - Test Steps
8. 预期结果 - Expected Results
9. 优先级 - Priority (P0/P1)

## Test Distribution

| Milestone | Description | Cases |
|-----------|-------------|-------|
| M1 | 基础架构与布局 (Architecture & Layout) | 15 |
| M2 | 组件配置与渲染 (Component Config & Rendering) | 48 |
| M3 | 看板管理功能 (Dashboard Management) | 23 |
| M4 | 高级功能 (Advanced Features) | 16 |

## Related Documentation

- `../docs/测试报告.md` - Test execution report
- `../docs/经理人看板PRD.md` - Product requirements
