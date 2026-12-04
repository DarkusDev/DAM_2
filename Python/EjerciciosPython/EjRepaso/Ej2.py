listaProductos = ["Camiseta", "Pantalón", "Zapatillas", "Chaqueta"]
precios = [15, 25, 50, 40]
precioPagar = 0


def mostrarProductos():
    i = 0
    for producto in listaProductos:
        print(i ,producto, " precio: ", precios[i])
        i += 1

while True:

    mostrarProductos()

    seleccion = int(input("Selecciona que producto quieres añadir: "))
    if seleccion == 5:
        break
    listaProductos.pop(seleccion)
    
    precioPagar += precios[seleccion]

    print(precioPagar)




