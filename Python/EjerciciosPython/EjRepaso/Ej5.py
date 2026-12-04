def precio_total(lista_precios):
    return sum(lista_precios)

def aplicar_descuento(total, porcentaje=10):
    return total - (total * porcentaje) /100

def fibonacci(n):
    serie = []
    a, b = 0, 1           
    for _ in range(n):
        serie.append(a)
        a, b = b, a + b   
    return serie

p1 = float(input("Precio del producto 1: "))
p2 = float(input("Precio del producto 2: "))
p3 = float(input("Precio del producto 3: "))

total = precio_total([p1, p2, p3])
total_descuento = aplicar_descuento(total)

print("Total:", total)
print("Total con descuento:", total_descuento)
print("Fibonacci:", fibonacci(10))