package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Random;

/**
 * 传送房间：玩家进入后会立即被随机传送到另一个房间。
 * 该类继承 Room，复用出口与物品管理功能，并额外维护一组可传送的目的地。
 * 通过传入不同的 Random 对象可以控制传送结果，便于单元测试。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class TeleportRoom extends Room
{
    /** 可被传送到的房间列表。 */
    private ArrayList<Room> destinations;

    /** 用于选择目的地的随机数生成器。 */
    private Random random;

    /**
     * 创建一个传送房间。
     *
     * @param description 房间描述文字
     */
    public TeleportRoom(String description)
    {
        super(description);
        destinations = new ArrayList<>();
        random = new Random();
    }

    /**
     * 增加一个可传送的目的地房间。
     *
     * @param room 目的地房间；null 会被忽略
     */
    public void addDestination(Room room)
    {
        if(room != null) {
            destinations.add(room);
        }
    }

    /**
     * 使用内部随机数生成器随机选择一个目的地。
     *
     * @return 目的地房间；没有目的地时返回 null
     */
    public Room getRandomDestination()
    {
        return getRandomDestination(random);
    }

    /**
     * 使用指定的随机数生成器随机选择一个目的地，便于测试时固定结果。
     *
     * @param random 随机数生成器
     * @return 目的地房间；没有目的地时返回 null
     */
    public Room getRandomDestination(Random random)
    {
        if(destinations.isEmpty()) {
            return null;
        }
        return destinations.get(random.nextInt(destinations.size()));
    }

    /**
     * 返回房间描述，并在末尾提示该房间具有传送效果。
     *
     * @return 完整描述字符串
     */
    @Override
    public String getLongDescription()
    {
        return super.getLongDescription() + "\nA strange force will teleport you away.";
    }
}
