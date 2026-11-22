#!/usr/bin/env lua

-- End-to-end test script for two CLI peers over localhost UDP.
-- Usage: lua e2e_test.lua

local function run(cmd)
	local ok, _, code = os.execute(cmd)
	if type(ok) == "number" then
		return ok == 0
	end
	return ok == true and (code == nil or code == 0)
end

local function read_file(path)
	local f = io.open(path, "r")
	if not f then
		return ""
	end
	local content = f:read("*a")
	f:close()
	return content or ""
end

local function sleep(sec)
	os.execute("sleep " .. tostring(sec))
end

local function wait_for(path, pattern, timeout_sec)
	local elapsed = 0
	local step = 0.15
	while elapsed < timeout_sec do
		if read_file(path):find(pattern, 1, true) ~= nil then
			return true
		end
		sleep(step)
		elapsed = elapsed + step
	end
	return false
end

print("[E2E] Compiling project...")
if not run("mvn -q compile") then
	io.stderr:write("[E2E] FAIL: mvn compile failed\n")
	os.exit(1)
end

local log_a = "/tmp/controlameesta_e2e_a.log"
local log_b = "/tmp/controlameesta_e2e_b.log"
local in_a = "/tmp/controlameesta_e2e_a.in"
local in_b = "/tmp/controlameesta_e2e_b.in"

os.execute(string.format("rm -f %s %s %s %s && mkfifo %s %s", log_a, log_b, in_a, in_b, in_a, in_b))

-- Start Peer A (port 5001) and Peer B (port 5002)
os.execute(string.format("./ce --cli -p 5001 < %s > %s 2>&1 &", in_a, log_a))
os.execute(string.format("./ce --cli -p 5002 < %s > %s 2>&1 &", in_b, log_b))

local pipe_a = assert(io.open(in_a, "w"))
local pipe_b = assert(io.open(in_b, "w"))

print("[E2E] Logging in alice (5001) and bob (5002)...")
pipe_a:write("alice\n")
pipe_a:flush()
pipe_b:write("bob\n")
pipe_b:flush()

-- Wait for both peers to discover each other
local ok_a = wait_for(log_a, "bob", 10)
local ok_b = wait_for(log_b, "alice", 10)

local ok_rename = false
if ok_a and ok_b then
	print("[E2E] Testing rename (alice -> alicia)...")
	pipe_a:write("rename alicia\n")
	pipe_a:flush()
	ok_rename = wait_for(log_b, "alicia", 5)
end

print("[E2E] Quitting peers...")
pipe_a:write("quit\n")
pipe_a:flush()
pipe_b:write("quit\n")
pipe_b:flush()
pipe_a:close()
pipe_b:close()
sleep(0.3)

local out_a = read_file(log_a)
local out_b = read_file(log_b)
os.execute(string.format("rm -f %s %s %s %s", log_a, log_b, in_a, in_b))

if ok_a and ok_b and ok_rename then
	print("[E2E] PASS: Discovery and rename succeeded!")
	os.exit(0)
else
	io.stderr:write(
		"[E2E] FAIL: E2E check failed (ok_a="
			.. tostring(ok_a)
			.. ", ok_b="
			.. tostring(ok_b)
			.. ", ok_rename="
			.. tostring(ok_rename)
			.. ").\n"
	)
	io.stderr:write("--- Peer A (alice) output ---\n" .. out_a .. "\n")
	io.stderr:write("--- Peer B (bob) output ---\n" .. out_b .. "\n")
	os.exit(1)
end
