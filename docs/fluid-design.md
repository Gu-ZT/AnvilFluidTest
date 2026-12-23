# 流体系统实验设计

本仓库将砧艺 `releases/26.1/1.6` 中的流体系统拆成两层：`fluid` 只处理流体属性、储存、管网拓扑和传输算法，`test` 负责方块实体、物品和客户端运行环境。

## 26.1 分支的现状

砧艺 26.1 的流体系统主要由以下部分组成：

- `api.fluid.network.FluidNetworkManager` 管理世界级网络缓存和拓扑脏标记。
- `api.fluid.network.FluidNetworkScanner` 通过管道、泵和容器端点扫描连通网络，并为泵计算势场。
- `api.fluid.network.FluidPipeNetwork` 负责端点分配、容器能力访问和气体压力源。
- `block.entity.TankFluidLayer` 负责储罐显示层。
- `block.entity.MultiFluidTankHandler` 保存多种流体，并为储罐能力提供插入和提取逻辑。

本实验保留了“拓扑缓存 + 端点分配”的总体方向，但将数据模型缩小为公开的 `FluidEndpoint`、`FluidStorage`、`FluidPump` 和 `FluidNetworkManager`，避免把测试方块注册代码放进库模块。

## 新的气体和密度规则

`FluidPropertiesRegistry` 为流体登记密度、气体标志和扩散速率。`FluidLayering` 按密度从高到低排序，密度较高的流体占据储罐较低位置。密度相同的流体再按注册表标识符排序，保证服务端和客户端顺序稳定。

管网重建后，`FluidNetworkGraph` 对每种气体寻找存量较高和存量较低的端点，每个网络刻转移不超过该气体扩散速率的数量。该过程只在端点通过管道连通时运行，因此气体会在管道系统内扩散，而不会跨网络移动。

红石泵使用泵方块的水平朝向作为输出方向。泵的两侧沿管道寻找端点，泵启动后把输入端流体移动到输出端。气体仍然执行扩散，泵输送和扩散可以在同一个网络中同时发生。

## AnvilLib 的使用方式

- `fluid.network` 使用 AnvilLib `NetworkRegistrar` 注册 `FluidNetworkSummaryPacket`，服务端每 20 刻向客户端同步管网摘要。
- `fluid.rpc.FluidDiagnosticsRpc` 使用 AnvilLib `@RemoteCallable`，测试物品可以调用服务端摘要 RPC。
- 流体算法没有复制 AnvilCraft 的方块注册层，测试方块通过 `FluidNetworkManager` 的登记接口接入网络。

## 参考实现

- [PigeonPlus](https://github.com/PigeonNian/PigeonPlus)，参考红石启动泵、气体流体和管网扫描适配。
- [Anvilcraft-Plasticraft](https://github.com/WhereisFff/Anvilcraft-Plasticraft)，参考流体层数据和气体相关处理。
