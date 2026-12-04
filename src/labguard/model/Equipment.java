package labguard.model;


public class Equipment {

    private String equipmentId;
    private String name;
    private int totalQuantity;
    private int availableQuantity;
    private String condition; 

    public Equipment(String equipmentId, String name, int totalQuantity,
                     int availableQuantity, String condition) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.condition = condition;
    }

    public String getEquipmentId()       { return equipmentId; }
    public String getName()              { return name; }
    public int getTotalQuantity()        { return totalQuantity; }
    public int getAvailableQuantity()    { return availableQuantity; }
    public String getCondition()         { return condition; }

    public void setAvailableQuantity(int qty) { this.availableQuantity = qty; }
    public void setCondition(String condition) { this.condition = condition; }

    @Override
    public String toString() {
        return String.format("| %-8s | %-22s | Total: %-3d | Available: %-3d | %s |",
                equipmentId, name, totalQuantity, availableQuantity, condition);
    }
}
