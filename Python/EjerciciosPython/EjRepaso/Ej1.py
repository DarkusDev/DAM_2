nombre = input("Introduce tu nombre:")
horasTrabajadas = int(input("Introduce las horas que has trabajado:"))
precioHora = int(input("Introduce el precio por hora:"))

if horasTrabajadas > 40:
    horasExtra = horasTrabajadas - 40
    salario = (horasTrabajadas * precioHora) + (horasExtra * (precioHora * 1.5))

salario = (horasTrabajadas * precioHora)

print(nombre, " ha cobrado un salario de: ", salario)