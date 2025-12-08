package model;

public class CartItem {
	private String idCustomer;
	private String idProduct;
	private int count;
	
	public CartItem(String idCustomer, String idProduct, int count) {
		super();
		this.idCustomer = idCustomer;
		this.idProduct = idProduct;
		this.count = count;
	}

	public String getIdCustomer() {
		return idCustomer;
	}

	public String getIdProduct() {
		return idProduct;
	}

	public int getCount() {
		return count;
	}
}
