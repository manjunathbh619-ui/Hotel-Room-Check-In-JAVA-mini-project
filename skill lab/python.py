'''import keyword
print(keyword.kwlist)

a=None
print(a)

a=3+5j
print(a)'''

'''a = [10,2.3, True, 'Hello',10]
print(a)'''

''' a = [2.3, True, 'Hello',10]
a.pop(0)
print(a)'''


'''a = {10,2.3,5j,False,'hi',(1,2)}
print(a)'''

'''a = {'a':10, 'b' :20}
print(a)'''

'''a = {'a': [10,20,30], 'b': 40}
print(a['a'][1])'''

'''a = 'Hello'
print(a[2:3+1:1])'''

'''a = 'Hello'
print(a[2:4])
print(a[-3:-2+1:1])'''

'''a = "good morning"
print(a[7:10+1:1])'''

''''a = 'Hello'
print(a[3:1-1:-1])'''

'''a = 'Hello'
print(a[3:1-1])
print(a[-2:-4-1])
print(a[::-1])'''

'''a = "good morning"
print(a[5::3])'''

'''a = "Good Morning"
print(a[-7::3])'''

'''a = "Good Morning"
print(a[-2:-8-1:-3])'''


'''a = eval(input("Enter: "))
print(a,type(a))'''


'''a = int(input("Enter: "))
if a%2==0:
    print("Even")
else:
    print("Odd")'''


'''l = eval(input("Enter: "))
if len(l) == 5:
    print("yes")
else:
    print("no")'''

'''print(ord('A'))
print(chr(65))'''


'''ch=input("Enter: ")
if "A"<=ch<="Z":
    print("Uppercase")
elif "a"<=ch<="z":
    print("Lowercase")
else:
    print("Not a letter")'''


'''un=input("enter username: ")
if un=="ft_manju":
    pw=input("enter password: ")
    if pw=="manju123":
        print("Login successful")
    else:
        print("Invalid password")'''


'''i = 1
while i < 51:
    if i%2==0:
        print(i)
    i += 1 '''


'''i=2
while i < 51:
    print(i)
    i += 2'''


'''n=int(input("Enter num: "))
rev=0
while n>0:
    ld=n%10
    rev=rev*10+ld
    n=n//10
print(rev)'''


''''for i in range(1,51):
    if i%2==0:
        print(i, 'even')'''


'''l = [10,20,30,40,50]
for i in l:
    print(i)'''


'''s=input("Enter: ")
output=""
for i in s:
    if "A"<=i<="Z":
        output += chr(ord(i)+32)
    elif "a"<=i<="z":
        output += chr(ord(i)-32)
    else:
        output += i
print(output)'''


'''s = input("Enter: ")
rev = ""
for i in s:
    rev = i + rev
print(rev)'''


'''for i in range(1,6):
    for j in range(1,6):
        print("*",end=" ")
    print()'''


'''for i in range(1, 6):
    for j in range(1, 6):
        if i == j:
            print("1", end=" ")
        else:
            print("@", end=" ")
    print()'''


'''def convert(s, out):
    out = ""
    for i in s:
        if 'a' <= i <= 'z':
            out += chr(ord(i) - 32)
        else:
            out += i
    return out
print(convert(input('Enter string: '),''))'''


'''def convert():
    s = input("Enter string: ")
    out = ""
    for i in s:
        if 'a' <= i <= 'z':
            out += chr(ord(i) - 32)
        else:
            out += i
    return out
print(convert())'''


'''class college:
   cname = 'GCEM'
   cloc = 'HOODI BANGALORE'
s1 = college()
print(s1.cname, s1.cloc)'''


'''class college:
    def __init__(self, name,phn,usn):
        self.name = name
        self.phn = phn
        self.usn = usn
    def display(self):
        print(self.name, self.phn, self.usn)
s1 = college('Manju', 9880187106, '1GD25CS076')
s2 = college('Ravi', 9876543210, '1GD25CS077')
s1.display()
s2.display()'''




        