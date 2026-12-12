# TorosamyGuild

公会系统：创建 / 解散公会、申请与审批、成员管理、捐赠积分、排行榜、展示面板，以及与 Residence 联动的公会领地。

## 功能特性

- **公会数据独立存档**：每个公会保存在 `Guilds/<uuid>.yml`，关闭服务器或定时任务会写回文件。
- **创建门槛**：可限制公会名长度与玩家累计在线时长；创建者自动成为会长。
- **申请制入会**：`/guild join <公会名>` 提交申请，会长用 `/guild check` 查看、`/guild accept` / `/guild deny` 处理。
- **成员管理**：会长可移出成员、改名、改头衔颜色，也可把公会整体转让给某位成员。
- **解散保护**：公会创建后需满 `delete-guild-cooldown` 分钟才能解散。
- **积分与捐赠**：玩家可用 Vault 货币向公会捐赠积分，积分决定公会等级（`积分 / 1000`）。
- **排行榜**：`/guild rank [页码]` 按等级排序展示，聊天栏点击公会名可打开该公会的展示面板。
- **展示面板**：`/guild open <公会名>` 打开公会信息界面，按钮的材质、Lore、点击脚本均可配置。
- **公会领地**：基于 Residence，可用选区创建公会领地、把自己已有领地设为公会领地，或消耗积分向外扩展。
- **自动保存**：`auto-save` 开启时按分钟周期保存，避免频繁读写文件。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 paper-api 编译） |
| 前置插件 | TorosamyCore、Residence、Vault（及经济插件）、PlaceholderAPI（均为 `depend`） |

## 安装

1. 将上述前置插件放入 `plugins/`，确认 Vault 已连接经济插件、Residence 正常工作。
2. 将 `TorosamyGuild.jar` 放入 `plugins/`。
3. 启动服务端，插件会生成 `plugins/TorosamyGuild/config.yml`、`lang.yml` 与 `Guilds/` 目录。
4. 按需调整创建门槛、领地价格、界面按钮，执行 `/guild reload` 生效。
5. 用权限插件给玩家分配对应权限节点。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/guild create <公会名>` | 创建公会，执行者成为会长 | `torosamyguild.create` |
| `/guild delete` | 解散自己的公会（会长，且需满冷却时间） | `torosamyguild.delete` |
| `/guild join <公会名>` | 向指定公会提交加入申请 | `torosamyguild.join` |
| `/guild apply` | 查看自己提交过的申请 | `torosamyguild.apply` |
| `/guild cancel <公会名>` | 取消向指定公会提交的申请 | `torosamyguild.cancel` |
| `/guild check` | 查看自己公会的入会申请列表 | `torosamyguild.check` |
| `/guild accept <玩家>` | 同意某位玩家的入会申请 | `torosamyguild.accept` |
| `/guild deny <玩家>` | 拒绝某位玩家的入会申请 | `torosamyguild.deny` |
| `/guild quit` | 退出当前公会（会长不能退出） | `torosamyguild.quit` |
| `/guild kick <玩家>` | 把成员移出公会（会长） | `torosamyguild.kick` |
| `/guild give <玩家>` | 把公会转让给某位成员（会长） | `torosamyguild.give` |
| `/guild rename <新名称>` | 修改公会名称（会长） | `torosamyguild.rename` |
| `/guild color <颜色>` | 修改公会头衔颜色（会长） | `torosamyguild.color` |
| `/guild donate <金额>` | 向自己的公会捐赠积分（扣除 Vault 余额） | `torosamyguild.donate` |
| `/guild rank [页码]` | 查看公会排行榜 | `torosamyguild.rank` |
| `/guild open <公会名>` | 打开指定公会的展示面板 | `torosamyguild.open` |
| `/guild res create <领地名称>` | 用当前选区创建公会领地 | `torosamyguild.res.create` |
| `/guild res set <领地名称>` | 把自己持有的领地设为公会领地 | `torosamyguild.res.set` |
| `/guild res expand <距离>` | 站在公会领地内，消耗公会积分向外扩展该方向 | `torosamyguild.res.expand` |
| `/guild help` | 查看指令帮助 | `torosamyguild.help` |
| `/guild reload` | 重载配置与全部公会 | `torosamyguild.admin` |
| `/guild save` | 立即保存全部公会 | `torosamyguild.admin` |

> `color` 参数可选值：`BLACK`、`DARK_BLUE`、`DARK_GREEN`、`DARK_AQUA`、`DARK_RED`、`DARK_PURPLE`、`GOLD`、`DARK_GRAY`、`GRAY`、`BLUE`、`GREEN`、`AQUA`、`RED`、`LIGHT_PURPLE`、`YELLOW`、`WHITE`。

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamyguild.create` / `delete` | 创建 / 解散公会 | OP |
| `torosamyguild.join` / `apply` / `cancel` | 申请、查看申请、取消申请 | OP |
| `torosamyguild.check` / `accept` / `deny` | 查看、同意、拒绝入会申请 | OP |
| `torosamyguild.quit` / `kick` / `give` | 退出、移出成员、转让公会 | OP |
| `torosamyguild.rename` / `color` | 改名、改颜色 | OP |
| `torosamyguild.donate` | 捐赠积分 | OP |
| `torosamyguild.rank` / `open` | 排行榜与展示面板 | OP |
| `torosamyguild.res.create` / `res.set` / `res.expand` | 公会领地相关操作 | OP |
| `torosamyguild.help` | 查看帮助 | OP |
| `torosamyguild.admin` | 重载与保存 | OP |

插件未在 `plugin.yml` 中声明权限节点，默认只有 OP 拥有。

## 配置文件

| 文件 | 说明 |
| --- | --- |
| `config.yml` | 名称长度、创建 / 解散门槛、领地价格、自动保存、展示面板按钮 |
| `lang.yml` | 全部提示文本、排行榜页眉页脚、指令帮助 |
| `Guilds/<uuid>.yml` | 每个公会的数据文件，由插件读写 |

### config.yml

```yaml
prefix-max-length: 5
prefix-min-length: 2

# 单位：分钟，公会创建后多久才允许解散
delete-guild-cooldown: 21600

# 玩家累计在线多少小时才能创建公会
create-time-condition: 72

# 排行榜一页展示多少个公会
max-page-show: 5

# 排行榜排序缓存时间（秒）
sort-rank-cooldown: 600

# 公会圈地单价：每个方块消耗多少积分
res-cost-block: 0.01

auto-save:
  enabled: true
  minutes: 30

no-guild-holder: "暂无公会"

default-guild-config:
  score: 0.0
  color: DARK_GRAY

gui-basic-info:
  item:
    display: '&6基本信息'
    material: NETHER_STAR
    lore:
      - '&6 ▪ &6&l会名&f:&e%guild_GuildName_prefix%'
      - '&6 ▪ &6&l会长&f:&e%guild_GuildName_owner%'
      - '&6 ▪ &6&l等级&f:&e%guild_GuildName_level%'
  menu-option:
    slot: 4
    leftScript:
      - '[player] res tp %guild_GuildName_residence%'
```

- `gui-basic-info` / `gui-member-donation` 均使用 `item`（展示物品）与 `menu-option`（`slot`、`leftScript`、`rightScript`、`denyScript`、`holder`）。
- 展示面板中的 `%guild_<公会名>_*%` 会被替换为对应公会的占位符值。

### 占位符（PlaceholderAPI）

| 变量 | 说明 |
| --- | --- |
| `%guild_prefix%` | 玩家所在公会的头衔，无公会时为 `default-guild-config` 生成的默认头衔 |
| `%guild_name%` | 玩家所在公会的名称，无公会时为 `no-guild-holder` |
| `%guild_<公会名>_prefix%` | 指定公会的头衔 |
| `%guild_<公会名>_owner%` | 指定公会的会长 |
| `%guild_<公会名>_uuid%` | 指定公会的唯一标识 |
| `%guild_<公会名>_residence%` | 指定公会的领地名称 |
| `%guild_<公会名>_score%` | 指定公会的积分 |
| `%guild_<公会名>_color%` | 指定公会的颜色代码 |
| `%guild_<公会名>_create-time%` | 指定公会的创建时间戳 |
| `%guild_<公会名>_level%` | 指定公会的等级（积分 / 1000） |

### 公会数据 `Guilds/<uuid>.yml`

由插件自动生成与维护，包含公会名、会长、成员、申请列表、捐赠记录、积分、颜色、领地名称与创建时间。请通过指令修改，直接编辑容易与内存数据不一致。

## 常见问题

**Q：创建公会提示“必须在线满 N 小时”？**
`create-time-condition` 按玩家累计游戏时长计算（单位小时），新号需要先累计在线。

**Q：解散公会提示还在冷却？**
`delete-guild-cooldown` 以分钟为单位，从公会创建时间开始计算，默认 21600 分钟（15 天）。

**Q：公会领地创建失败？**
需要先用 Residence 的选区工具圈好区域，且公会积分足够支付“选区方块数 × `res-cost-block`”；同一公会只能有一个领地。

**Q：`/guild donate` 提示积分不足？**
该提示来自 Vault 余额校验，确认玩家账户余额与经济插件正常工作。

**Q：改完配置公会发生错乱？**
执行 `/guild reload` 会重新读取配置并重新加载全部公会（内存中的未保存数据会被覆盖），改动较大时建议先 `/guild save`。

## 开源协议

[GPL-3.0 license](./LICENSE)