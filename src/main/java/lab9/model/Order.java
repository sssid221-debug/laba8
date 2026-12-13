package lab9.model;

/**
 * Заказ на обувь.
 *
 * @param id       идентификатор заказа
 * @param shoeType тип (марка) обуви
 * @param quantity количество пар
 */
public record Order(int id, String shoeType, int quantity) {
}
